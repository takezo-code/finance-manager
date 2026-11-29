package com.portfolio.finance.report;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.account.AccountType;
import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    /** "Today" is frozen at 2026-11-24, so "current month" is always November 2026. */
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-24T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private ReportRepository repository;

    @Mock
    private AccountRepository accountRepository;

    private ReportService service;

    @BeforeEach
    void setUp() {
        service = new ReportService(repository, accountRepository, FIXED_CLOCK);
    }

    @Test
    @DisplayName("without a month, reports on the current month (first to last day)")
    void defaultsToCurrentMonth() {
        when(repository.sumByCategory(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null))
                .thenReturn(List.of(new CategoryTotal(1L, "Salary", CategoryType.INCOME, new BigDecimal("6000.00"))));

        MonthlyReport report = service.monthly(null, null);

        assertThat(report.month()).isEqualTo(YearMonth.of(2026, 11));
        assertThat(report.account()).isNull();
        assertThat(report.totalIncome()).isEqualByComparingTo("6000.00");
    }

    @Test
    @DisplayName("filters by account and shows which account the report is about")
    void filtersByAccount() {
        Account wallet = new Account("Wallet", AccountType.WALLET, BigDecimal.ZERO);
        ReflectionTestUtils.setField(wallet, "id", 3L);
        when(accountRepository.findById(3L)).thenReturn(Optional.of(wallet));
        when(repository.sumByCategory(any(), any(), any())).thenReturn(List.of());

        MonthlyReport report = service.monthly(YearMonth.of(2026, 10), 3L);

        assertThat(report.account().name()).isEqualTo("Wallet");
        verify(repository).sumByCategory(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), 3L);
    }

    @Test
    @DisplayName("an unknown account is a 404, not an empty report")
    void unknownAccount() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.monthly(YearMonth.of(2026, 11), 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("error.not-found [resource.account, 99]");

        verifyNoInteractions(repository);
    }
}
