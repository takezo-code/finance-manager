package com.portfolio.finance.goal;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.account.AccountTotals;
import com.portfolio.finance.goal.dto.GoalRequest;
import com.portfolio.finance.goal.dto.GoalResponse;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Goal business rules.
 *
 * The service gathers what the goal needs (the account balance and today's date)
 * and lets Goal.progress() do the math.
 */
@Service
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository repository;
    private final AccountRepository accountRepository;
    private final Clock clock;

    public GoalService(GoalRepository repository, AccountRepository accountRepository, Clock clock) {
        this.repository = repository;
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    public Page<GoalResponse> list(Long accountId, Pageable pageable) {
        Page<Goal> page = (accountId == null)
                ? repository.findAll(pageable)
                : repository.findByAccountId(accountId, pageable);

        // One query for the balances of every account used by the goals on this page.
        List<Long> accountIds = page.getContent().stream()
                .map(goal -> goal.getAccount().getId())
                .distinct()
                .toList();
        Map<Long, AccountTotals> totals = totalsFor(accountIds);
        LocalDate today = LocalDate.now(clock);

        return page.map(goal -> toResponse(goal, totals, today));
    }

    public GoalResponse findById(Long id) {
        Goal goal = findEntity(id);
        return toResponse(goal, totalsFor(List.of(goal.getAccount().getId())), LocalDate.now(clock));
    }

    @Transactional
    public GoalResponse create(GoalRequest request) {
        Account account = findAccount(request.accountId());
        Goal goal = repository.save(
                new Goal(request.name(), request.targetAmount(), request.deadline(), account));
        return toResponse(goal, totalsFor(List.of(account.getId())), LocalDate.now(clock));
    }

    @Transactional
    public GoalResponse update(Long id, GoalRequest request) {
        Goal goal = findEntity(id);
        Account account = findAccount(request.accountId());
        goal.update(request.name(), request.targetAmount(), request.deadline(), account);
        return toResponse(goal, totalsFor(List.of(account.getId())), LocalDate.now(clock));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private static GoalResponse toResponse(Goal goal, Map<Long, AccountTotals> totals, LocalDate today) {
        Account account = goal.getAccount();
        AccountTotals accountTotals = totals.getOrDefault(account.getId(), AccountTotals.none(account.getId()));
        GoalProgress progress = goal.progress(account.currentBalance(accountTotals), today);
        return GoalResponse.from(goal, progress);
    }

    private Map<Long, AccountTotals> totalsFor(Collection<Long> accountIds) {
        if (accountIds.isEmpty()) {
            return Map.of();
        }
        return accountRepository.sumTransactionsByAccount(accountIds).stream()
                .collect(Collectors.toMap(AccountTotals::accountId, Function.identity()));
    }

    private Goal findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }
}
