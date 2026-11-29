package com.portfolio.finance.report;

import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.report.MonthlyReport.CategoryLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Pure calculation: no Spring, no mocks, no database. */
class MonthlyReportTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    @Test
    @DisplayName("sums income and expenses and calculates the balance")
    void totalsAndBalance() {
        MonthlyReport report = MonthlyReport.calculate(NOVEMBER, null, List.of(
                income(1L, "Salary", "6000.00"),
                income(2L, "Freelance", "1500.00"),
                expense(3L, "Housing", "2200.00"),
                expense(4L, "Groceries", "800.00")));

        assertThat(report.totalIncome()).isEqualByComparingTo("7500.00");
        assertThat(report.totalExpense()).isEqualByComparingTo("3000.00");
        assertThat(report.balance()).isEqualByComparingTo("4500.00");
    }

    @Test
    @DisplayName("splits lines by type, keeps the query order and calculates each share")
    void linesAndPercentages() {
        MonthlyReport report = MonthlyReport.calculate(NOVEMBER, null, List.of(
                expense(3L, "Housing", "2200.00"),
                income(1L, "Salary", "6000.00"),
                expense(4L, "Groceries", "800.00")));

        assertThat(report.income()).extracting(line -> line.category().name()).containsExactly("Salary");
        assertThat(report.income().getFirst().percentage()).isEqualTo(100);

        // Expense shares are relative to the expenses (3000), not to the income.
        assertThat(report.expenses()).extracting(line -> line.category().name())
                .containsExactly("Housing", "Groceries");
        assertThat(report.expenses()).extracting(CategoryLine::percentage).containsExactly(73, 27);
    }

    @Test
    @DisplayName("a month that spent more than it earned has a negative balance")
    void negativeBalance() {
        MonthlyReport report = MonthlyReport.calculate(NOVEMBER, null, List.of(
                income(1L, "Salary", "1000.00"),
                expense(3L, "Housing", "1200.50")));

        assertThat(report.balance()).isEqualByComparingTo("-200.50");
    }

    @Test
    @DisplayName("a month without transactions returns zeros and empty lists, without dividing by zero")
    void emptyMonth() {
        MonthlyReport report = MonthlyReport.calculate(NOVEMBER, null, List.of());

        assertThat(report.totalIncome()).isEqualByComparingTo("0");
        assertThat(report.totalExpense()).isEqualByComparingTo("0");
        assertThat(report.balance()).isEqualByComparingTo("0");
        assertThat(report.income()).isEmpty();
        assertThat(report.expenses()).isEmpty();
    }

    @Test
    @DisplayName("the period covers the whole month, including February in leap years")
    void period() {
        MonthlyReport report = MonthlyReport.calculate(YearMonth.of(2028, 2), null, List.of());

        assertThat(report.from()).isEqualTo(LocalDate.of(2028, 2, 1));
        assertThat(report.to()).isEqualTo(LocalDate.of(2028, 2, 29));
    }

    private static CategoryTotal income(Long id, String name, String total) {
        return new CategoryTotal(id, name, CategoryType.INCOME, new BigDecimal(total));
    }

    private static CategoryTotal expense(Long id, String name, String total) {
        return new CategoryTotal(id, name, CategoryType.EXPENSE, new BigDecimal(total));
    }
}
