package com.portfolio.finance.transaction;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.category.Category;
import com.portfolio.finance.category.CategoryRepository;
import com.portfolio.finance.shared.exception.InvalidRequestException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import com.portfolio.finance.transaction.dto.TransactionFilter;
import com.portfolio.finance.transaction.dto.TransactionRequest;
import com.portfolio.finance.transaction.dto.TransactionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Transaction business rules.
 *
 * Note the dependency direction: transaction depends on account and category
 * (a transaction needs them), never the other way around.
 */
@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository repository,
                              AccountRepository accountRepository,
                              CategoryRepository categoryRepository) {
        this.repository = repository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<TransactionResponse> list(TransactionFilter filter, Pageable pageable) {
        if (filter.from() != null && filter.to() != null && filter.from().isAfter(filter.to())) {
            throw new InvalidRequestException("'from' must be on or before 'to'");
        }
        return repository.findAll(TransactionSpecifications.matching(filter), pageable)
                .map(TransactionResponse::from);
    }

    public TransactionResponse findById(Long id) {
        return TransactionResponse.from(findEntity(id));
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Transaction transaction = new Transaction(
                request.description(),
                request.amount(),
                request.date(),
                findAccount(request.accountId()),
                findCategory(request.categoryId()));
        return TransactionResponse.from(repository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = findEntity(id);
        transaction.update(
                request.description(),
                request.amount(),
                request.date(),
                findAccount(request.accountId()),
                findCategory(request.categoryId()));
        return TransactionResponse.from(transaction);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private Transaction findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
