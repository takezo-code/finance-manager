package com.portfolio.finance.transaction;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.account.AccountType;
import com.portfolio.finance.category.Category;
import com.portfolio.finance.category.CategoryRepository;
import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.shared.exception.InvalidRequestException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import com.portfolio.finance.transaction.dto.TransactionFilter;
import com.portfolio.finance.transaction.dto.TransactionRequest;
import com.portfolio.finance.transaction.dto.TransactionResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private TransactionService service;

    private final Account checking = new Account("Main Checking", AccountType.CHECKING, BigDecimal.ZERO);
    private final Category groceries = new Category("Groceries", CategoryType.EXPENSE);

    private static TransactionRequest request(Long accountId, Long categoryId) {
        return new TransactionRequest(" Supermarket ", new BigDecimal("99.90"),
                LocalDate.of(2026, 11, 20), accountId, categoryId);
    }

    @Test
    @DisplayName("creates a transaction and takes its type from the category")
    void createsTransaction() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(checking));
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(groceries));
        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = service.create(request(1L, 3L));

        assertThat(response.description()).isEqualTo("Supermarket");
        assertThat(response.amount()).isEqualByComparingTo("99.90");
        assertThat(response.type()).isEqualTo(CategoryType.EXPENSE);
        assertThat(response.account().name()).isEqualTo("Main Checking");
        assertThat(response.category().name()).isEqualTo("Groceries");
    }

    @Test
    @DisplayName("does not create a transaction for an account that does not exist")
    void unknownAccount() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(99L, 3L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("error.not-found [resource.account, 99]");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("does not create a transaction for a category that does not exist")
    void unknownCategory() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(checking));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(1L, 99L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("error.not-found [resource.category, 99]");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("rejects a period where 'from' is after 'to'")
    void rejectsInvertedPeriod() {
        var filter = new TransactionFilter(null, null, null,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1));

        assertThatThrownBy(() -> service.list(filter, Pageable.unpaged()))
                .isInstanceOf(InvalidRequestException.class);

        verifyNoInteractions(repository);
    }
}
