package com.portfolio.finance.account;

import com.portfolio.finance.account.dto.AccountRequest;
import com.portfolio.finance.account.dto.AccountResponse;
import com.portfolio.finance.shared.exception.BusinessRuleException;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;

    @InjectMocks
    private AccountService service;

    @Test
    @DisplayName("creates an account keeping the exact initial balance")
    void createsAccount() {
        var request = new AccountRequest(" Nubank ", AccountType.CHECKING, new BigDecimal("1234.56"));
        when(repository.existsByNameIgnoreCase("Nubank")).thenReturn(false);
        when(repository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponse response = service.create(request);

        assertThat(response.name()).isEqualTo("Nubank");
        assertThat(response.type()).isEqualTo(AccountType.CHECKING);
        // isEqualByComparingTo ignores scale: 1234.56 == 1234.560 (equals() would say false)
        assertThat(response.initialBalance()).isEqualByComparingTo("1234.56");
    }

    @Test
    @DisplayName("does not create an account with a duplicate name")
    void rejectsDuplicate() {
        var request = new AccountRequest("Wallet", AccountType.WALLET, BigDecimal.ZERO);
        when(repository.existsByNameIgnoreCase("Wallet")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Wallet");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("updates name, type and initial balance")
    void updatesAccount() {
        var existing = new Account("Wallet", AccountType.WALLET, new BigDecimal("150.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNameIgnoreCaseAndIdNot("Cash", 1L)).thenReturn(false);

        AccountResponse response = service.update(1L,
                new AccountRequest("Cash", AccountType.WALLET, new BigDecimal("80.50")));

        assertThat(response.name()).isEqualTo("Cash");
        assertThat(response.initialBalance()).isEqualByComparingTo("80.50");
    }

    @Test
    @DisplayName("current balance = initial balance + income - expenses")
    void calculatesCurrentBalance() {
        var account = new Account("Main", AccountType.CHECKING, new BigDecimal("1000.00"));
        // In production the database generates the id; in a unit test we set it ourselves.
        ReflectionTestUtils.setField(account, "id", 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        when(repository.sumTransactionsByAccount(List.of(1L))).thenReturn(List.of(
                new AccountTotals(1L, new BigDecimal("500.00"), new BigDecimal("120.35"))));

        AccountResponse response = service.findById(1L);

        assertThat(response.initialBalance()).isEqualByComparingTo("1000.00");
        assertThat(response.currentBalance()).isEqualByComparingTo("1379.65");
    }

    @Test
    @DisplayName("current balance equals initial balance when there are no transactions")
    void balanceWithoutTransactions() {
        var account = new Account("Main", AccountType.CHECKING, new BigDecimal("1000.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        when(repository.sumTransactionsByAccount(List.of(1L))).thenReturn(List.of());

        assertThat(service.findById(1L).currentBalance()).isEqualByComparingTo("1000.00");
    }

    @Test
    @DisplayName("does not delete an account that has transactions")
    void blocksDeleteWithTransactions() {
        var account = new Account("Main", AccountType.CHECKING, BigDecimal.ZERO);
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        when(repository.hasTransactions(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Account 'Main' has transactions and cannot be deleted");

        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("does not delete an account that has goals")
    void blocksDeleteWithGoals() {
        var account = new Account("Savings", AccountType.SAVINGS, BigDecimal.ZERO);
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        when(repository.hasTransactions(1L)).thenReturn(false);
        when(repository.hasGoals(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Account 'Savings' has goals and cannot be deleted");

        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("deletes an account without transactions or goals")
    void deletesAccount() {
        var account = new Account("Old", AccountType.WALLET, BigDecimal.ZERO);
        when(repository.findById(2L)).thenReturn(Optional.of(account));
        when(repository.hasTransactions(2L)).thenReturn(false);
        when(repository.hasGoals(2L)).thenReturn(false);

        service.delete(2L);

        verify(repository).delete(account);
    }

    @Test
    @DisplayName("throws not found when the account does not exist")
    void notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Account with id 99 not found");
    }
}
