package com.portfolio.finance.account;

import com.portfolio.finance.account.dto.AccountRequest;
import com.portfolio.finance.account.dto.AccountResponse;
import com.portfolio.finance.shared.exception.BusinessRuleException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Account business rules. Same structure as CategoryService, plus the calculated balance. */
@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Page<AccountResponse> list(AccountType type, Pageable pageable) {
        Page<Account> page = (type == null)
                ? repository.findAll(pageable)
                : repository.findByType(type, pageable);

        // One query for the totals of every account on this page (not one query per account).
        Map<Long, AccountTotals> totals = totalsFor(page.map(Account::getId).getContent());
        return page.map(account -> toResponse(account, totals));
    }

    public AccountResponse findById(Long id) {
        Account account = findEntity(id);
        return toResponse(account, totalsFor(List.of(id)));
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException(duplicateMessage(request));
        }
        Account account = repository.save(
                new Account(request.name(), request.type(), request.initialBalance()));
        // A brand-new account has no transactions yet: current balance = initial balance.
        return AccountResponse.from(account, AccountTotals.none(account.getId()));
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new BusinessRuleException(duplicateMessage(request));
        }
        account.update(request.name(), request.type(), request.initialBalance());
        return toResponse(account, totalsFor(List.of(id)));
    }

    @Transactional
    public void delete(Long id) {
        Account account = findEntity(id);
        if (repository.hasTransactions(id)) {
            throw new BusinessRuleException(
                    "Account '%s' has transactions and cannot be deleted".formatted(account.getName()));
        }
        if (repository.hasGoals(id)) {
            throw new BusinessRuleException(
                    "Account '%s' has goals and cannot be deleted".formatted(account.getName()));
        }
        repository.delete(account);
    }

    private Map<Long, AccountTotals> totalsFor(Collection<Long> accountIds) {
        if (accountIds.isEmpty()) {
            return Map.of();
        }
        return repository.sumTransactionsByAccount(accountIds).stream()
                .collect(Collectors.toMap(AccountTotals::accountId, Function.identity()));
    }

    private static AccountResponse toResponse(Account account, Map<Long, AccountTotals> totals) {
        AccountTotals accountTotals = totals.getOrDefault(account.getId(), AccountTotals.none(account.getId()));
        return AccountResponse.from(account, accountTotals);
    }

    private Account findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private static String duplicateMessage(AccountRequest request) {
        return "An account named '%s' already exists".formatted(request.name().trim());
    }
}
