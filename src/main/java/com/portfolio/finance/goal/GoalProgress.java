package com.portfolio.finance.goal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * How far a goal is from its target. A "value object": no id, no database, just a calculation.
 *
 * Everything it needs comes as parameters (including today's date), so it is a pure function:
 * same input, same output. That makes it trivial to test without Spring, mocks or a database.
 *
 * @param savedAmount           how much counts towards the goal (account balance, never below zero)
 * @param remainingAmount       how much is still missing (zero when completed)
 * @param percentage            0 to 100, rounded down (99.99% is still 99, not "done")
 * @param daysLeft              days until the deadline (zero when it has passed)
 * @param monthlySavingNeeded   how much to save per month to make it in time (zero unless IN_PROGRESS)
 * @param status                IN_PROGRESS, COMPLETED or OVERDUE
 */
public record GoalProgress(
        BigDecimal savedAmount,
        BigDecimal remainingAmount,
        int percentage,
        long daysLeft,
        BigDecimal monthlySavingNeeded,
        GoalStatus status
) {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public static GoalProgress calculate(BigDecimal targetAmount, BigDecimal accountBalance,
                                         LocalDate deadline, LocalDate today) {
        // A negative balance (overdraft) counts as nothing saved.
        BigDecimal saved = accountBalance.max(BigDecimal.ZERO);
        BigDecimal remaining = targetAmount.subtract(saved).max(BigDecimal.ZERO);

        // BigDecimal division needs an explicit scale and rounding mode, otherwise
        // a result like 1/3 (infinite decimals) throws ArithmeticException.
        int percentage = saved.multiply(ONE_HUNDRED)
                .divide(targetAmount, 0, RoundingMode.DOWN)
                .min(ONE_HUNDRED)
                .intValue();

        long daysLeft = Math.max(0, ChronoUnit.DAYS.between(today, deadline));

        GoalStatus status;
        if (remaining.signum() == 0) {
            status = GoalStatus.COMPLETED;
        } else if (today.isAfter(deadline)) {
            status = GoalStatus.OVERDUE;
        } else {
            status = GoalStatus.IN_PROGRESS;
        }

        BigDecimal monthlySavingNeeded = (status == GoalStatus.IN_PROGRESS)
                ? monthlySaving(remaining, today, deadline)
                : BigDecimal.ZERO;

        return new GoalProgress(saved, remaining, percentage, daysLeft, monthlySavingNeeded, status);
    }

    /** Remaining amount split over the months left, counting the current month (rounded up to the cent). */
    private static BigDecimal monthlySaving(BigDecimal remaining, LocalDate today, LocalDate deadline) {
        long monthsLeft = ChronoUnit.MONTHS.between(today.withDayOfMonth(1), deadline.withDayOfMonth(1)) + 1;
        return remaining.divide(BigDecimal.valueOf(monthsLeft), 2, RoundingMode.UP);
    }
}
