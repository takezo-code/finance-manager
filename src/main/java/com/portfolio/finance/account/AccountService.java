package com.portfolio.finance.account;

import com.portfolio.finance.account.dto.AccountRequest;
import com.portfolio.finance.account.dto.AccountResponse;
import com.portfolio.finance.shared.exception.BusinessRuleException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Account business rules. Same structure as CategoryService. */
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
        return page.map(AccountResponse::from);
    }

    public AccountResponse findById(Long id) {
        return AccountResponse.from(findEntity(id));
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException(duplicateMessage(request));
        }
        Account account = repository.save(
                new Account(request.name(), request.type(), request.initialBalance()));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new BusinessRuleException(duplicateMessage(request));
        }
        account.update(request.name(), request.type(), request.initialBalance());
        return AccountResponse.from(account);
    }

    @Transactional
    public void delete(Long id) {
        // TODO (once Transaction exists): block deleting an account that has transactions.
        repository.delete(findEntity(id));
    }

    private Account findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private static String duplicateMessage(AccountRequest request) {
        return "An account named '%s' already exists".formatted(request.name().trim());
    }
}
