package com.portfolio.finance.goal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure unit test: no Spring, no mocks, no database. Just input → output.
 * This is the kind of code that is easiest (and cheapest) to test thoroughly.
 */
class GoalProgressTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 24);

    private static GoalProgress progress(String target, String balance, LocalDate deadline) {
        return GoalProgress.calculate(new BigDecimal(target), new BigDecimal(balance), deadline, TODAY);
    }

    @Test
    @DisplayName("in progress: shows saved, remaining, percentage and days left")
    void inProgress() {
        GoalProgress progress = progress("1000.00", "250.00", LocalDate.of(2026, 12, 24));

        assertThat(progress.status()).isEqualTo(GoalStatus.IN_PROGRESS);
        assertThat(progress.savedAmount()).isEqualByComparingTo("250.00");
        assertThat(progress.remainingAmount()).isEqualByComparingTo("750.00");
        assertThat(progress.percentage()).isEqualTo(25);
        assertThat(progress.daysLeft()).isEqualTo(30);
    }

    @Test
    @DisplayName("monthly saving splits the remaining amount over the months left, current month included")
    void monthlySaving() {
        // Nov/2026 to Jan/2027 = 3 months (Nov, Dec, Jan); 1000 / 3 = 333.333... → rounded UP to 333.34
        GoalProgress progress = progress("1000.00", "0.00", LocalDate.of(2027, 1, 15));

        assertThat(progress.monthlySavingNeeded()).isEqualByComparingTo("333.34");
    }

    @Test
    @DisplayName("completed when the balance reaches the target, capped at 100%")
    void completed() {
        GoalProgress progress = progress("500.00", "750.00", LocalDate.of(2027, 1, 1));

        assertThat(progress.status()).isEqualTo(GoalStatus.COMPLETED);
        assertThat(progress.percentage()).isEqualTo(100);
        assertThat(progress.remainingAmount()).isEqualByComparingTo("0");
        assertThat(progress.monthlySavingNeeded()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("completed wins over overdue: reaching the target late still counts")
    void completedAfterDeadline() {
        GoalProgress progress = progress("500.00", "500.00", LocalDate.of(2026, 1, 1));

        assertThat(progress.status()).isEqualTo(GoalStatus.COMPLETED);
    }

    @Test
    @DisplayName("overdue when the deadline passed without reaching the target")
    void overdue() {
        GoalProgress progress = progress("1000.00", "400.00", LocalDate.of(2026, 11, 23));

        assertThat(progress.status()).isEqualTo(GoalStatus.OVERDUE);
        assertThat(progress.daysLeft()).isZero();
        assertThat(progress.monthlySavingNeeded()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("the deadline day itself is still in progress")
    void deadlineIsToday() {
        GoalProgress progress = progress("1000.00", "400.00", TODAY);

        assertThat(progress.status()).isEqualTo(GoalStatus.IN_PROGRESS);
        assertThat(progress.daysLeft()).isZero();
        assertThat(progress.monthlySavingNeeded()).isEqualByComparingTo("600.00");
    }

    @Test
    @DisplayName("a negative balance counts as nothing saved")
    void negativeBalance() {
        GoalProgress progress = progress("1000.00", "-200.00", LocalDate.of(2027, 1, 1));

        assertThat(progress.savedAmount()).isEqualByComparingTo("0");
        assertThat(progress.remainingAmount()).isEqualByComparingTo("1000.00");
        assertThat(progress.percentage()).isZero();
    }

    @Test
    @DisplayName("percentage is rounded down: 99.99% is not shown as done")
    void percentageRoundsDown() {
        GoalProgress progress = progress("100.00", "99.99", LocalDate.of(2027, 1, 1));

        assertThat(progress.percentage()).isEqualTo(99);
        assertThat(progress.status()).isEqualTo(GoalStatus.IN_PROGRESS);
    }
}
