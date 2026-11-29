package com.portfolio.finance.goal;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountRepository;
import com.portfolio.finance.account.AccountTotals;
import com.portfolio.finance.account.AccountType;
import com.portfolio.finance.goal.dto.GoalRequest;
import com.portfolio.finance.goal.dto.GoalResponse;
import com.portfolio.finance.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    /** "Today" is frozen at 2026-11-24 for every test, no matter when they run. */
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-24T12:00:00Z"), ZoneOffset.UTC);

    @Mock
    private GoalRepository repository;

    @Mock
    private AccountRepository accountRepository;

    private GoalService service;

    private Account savings;

    @BeforeEach
    void setUp() {
        // Built by hand (instead of @InjectMocks) because Clock is a real object, not a mock.
        service = new GoalService(repository, accountRepository, FIXED_CLOCK);

        savings = new Account("Savings", AccountType.SAVINGS, new BigDecimal("1000.00"));
        ReflectionTestUtils.setField(savings, "id", 1L);
    }

    @Test
    @DisplayName("creates a goal and calculates its progress from the account balance")
    void createsGoal() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savings));
        when(repository.save(any(Goal.class))).thenAnswer(invocation -> invocation.getArgument(0));
        // balance = 1000 initial + 500 income - 0 expense = 1500
        when(accountRepository.sumTransactionsByAccount(List.of(1L)))
                .thenReturn(List.of(new AccountTotals(1L, new BigDecimal("500.00"), BigDecimal.ZERO)));

        GoalResponse response = service.create(
                new GoalRequest("Laptop", new BigDecimal("6000.00"), LocalDate.of(2027, 2, 28), 1L));

        assertThat(response.account().name()).isEqualTo("Savings");
        assertThat(response.progress().savedAmount()).isEqualByComparingTo("1500.00");
        assertThat(response.progress().percentage()).isEqualTo(25);
        assertThat(response.progress().status()).isEqualTo(GoalStatus.IN_PROGRESS);
        // Nov, Dec, Jan, Feb = 4 months; 4500 / 4 = 1125.00
        assertThat(response.progress().monthlySavingNeeded()).isEqualByComparingTo("1125.00");
    }

    @Test
    @DisplayName("lists goals with ONE balance query for all their accounts")
    void listsWithOneBalanceQuery() {
        var first = new Goal("Trip", new BigDecimal("5000.00"), LocalDate.of(2027, 6, 1), savings);
        var second = new Goal("Bike", new BigDecimal("2000.00"), LocalDate.of(2026, 10, 1), savings);
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(first, second)));
        when(accountRepository.sumTransactionsByAccount(List.of(1L))).thenReturn(List.of());

        List<GoalResponse> goals = service.list(null, Pageable.unpaged()).getContent();

        assertThat(goals).extracting(goal -> goal.progress().status())
                .containsExactly(GoalStatus.IN_PROGRESS, GoalStatus.OVERDUE);
        // Both goals use the same account: its balance is fetched once, not once per goal.
        verify(accountRepository, times(1)).sumTransactionsByAccount(any());
    }

    @Test
    @DisplayName("does not create a goal for an account that does not exist")
    void unknownAccount() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(
                new GoalRequest("Laptop", BigDecimal.TEN, LocalDate.of(2027, 1, 1), 99L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("error.not-found [resource.account, 99]");

        verify(repository, never()).save(any());
    }
}
