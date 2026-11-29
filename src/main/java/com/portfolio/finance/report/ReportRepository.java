package com.portfolio.finance.report;

import com.portfolio.finance.transaction.Transaction;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Read-only queries for reports.
 *
 * It extends Repository (the empty marker interface), not JpaRepository: Spring Data still
 * implements the @Query methods, but there is no save/delete here. Reports only read data;
 * writing transactions is TransactionRepository's job.
 */
public interface ReportRepository extends Repository<Transaction, Long> {

    /**
     * Total per category in a period, in ONE query (SUM + GROUP BY in the database).
     *
     * accountId is optional: "(:accountId is null or ...)" turns the filter off when it is null,
     * so the same query serves "all accounts" and "one account".
     *
     * Categories without transactions in the period do not appear (there is no row to group).
     */
    @Query("""
            select new com.portfolio.finance.report.CategoryTotal(
                t.category.id, t.category.name, t.category.type, sum(t.amount))
            from Transaction t
            where t.date between :from and :to
              and (:accountId is null or t.account.id = :accountId)
            group by t.category.id, t.category.name, t.category.type
            order by sum(t.amount) desc, t.category.name
            """)
    List<CategoryTotal> sumByCategory(@Param("from") LocalDate from,
                                      @Param("to") LocalDate to,
                                      @Param("accountId") Long accountId);
}
