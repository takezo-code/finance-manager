package com.portfolio.finance.report;

import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.shared.dto.Reference;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Income, expenses and balance of one month, with the total of each category.
 *
 * Same idea as GoalProgress: a value object built by a pure function (calculate) from data the
 * service already fetched. No Spring, no database, so the math is easy to test.
 *
 * {
 *   "month": "2026-11", "from": "2026-11-01", "to": "2026-11-30", "account": null,
 *   "totalIncome": 6000.00, "totalExpense": 3214.00, "balance": 2786.00,
 *   "income":   [ { "category": { "id": 1, "name": "Salary" }, "total": 6000.00, "percentage": 100 } ],
 *   "expenses": [ { "category": { "id": 4, "name": "Housing" }, "total": 2200.00, "percentage": 68 }, ... ]
 * }
 *
 * @param account  the account the report is filtered by, or null for all accounts
 * @param balance  totalIncome - totalExpense: what was left (or missing) at the end of the month
 */
public record MonthlyReport(
        YearMonth month,
        LocalDate from,
        LocalDate to,
        Reference account,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        List<CategoryLine> income,
        List<CategoryLine> expenses
) {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    /**
     * One category in the report.
     *
     * @param percentage share of the category inside its own type (an expense line is a share of
     *                   all expenses), rounded to the nearest whole number. Because of rounding the
     *                   lines may add up to 99 or 101.
     */
    public record CategoryLine(Reference category, BigDecimal total, int percentage) {
    }

    /** @param totals one row per category, already ordered (biggest first) by the query. */
    public static MonthlyReport calculate(YearMonth month, Reference account, List<CategoryTotal> totals) {
        List<CategoryTotal> incomeTotals = ofType(totals, CategoryType.INCOME);
        List<CategoryTotal> expenseTotals = ofType(totals, CategoryType.EXPENSE);

        BigDecimal totalIncome = sum(incomeTotals);
        BigDecimal totalExpense = sum(expenseTotals);

        return new MonthlyReport(
                month,
                month.atDay(1),
                month.atEndOfMonth(),
                account,
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                lines(incomeTotals, totalIncome),
                lines(expenseTotals, totalExpense));
    }

    private static List<CategoryTotal> ofType(List<CategoryTotal> totals, CategoryType type) {
        return totals.stream().filter(total -> total.type() == type).toList();
    }

    /** Starts at ZERO with scale 2, so an empty month returns 0.00 and not 0. */
    private static BigDecimal sum(List<CategoryTotal> totals) {
        return totals.stream()
                .map(CategoryTotal::total)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    private static List<CategoryLine> lines(List<CategoryTotal> totals, BigDecimal typeTotal) {
        return totals.stream()
                .map(total -> new CategoryLine(
                        new Reference(total.categoryId(), total.categoryName()),
                        total.total(),
                        percentage(total.total(), typeTotal)))
                .toList();
    }

    private static int percentage(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) {
            return 0;
        }
        return part.multiply(ONE_HUNDRED).divide(whole, 0, RoundingMode.HALF_UP).intValue();
    }
}
