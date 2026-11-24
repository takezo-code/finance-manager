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

import java.math.BigDecimal;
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
    @DisplayName("throws not found when the account does not exist")
    void notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Account with id 99 not found");
    }
}
