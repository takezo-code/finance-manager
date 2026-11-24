package com.portfolio.finance.account;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Page<Account> findByType(AccountType type, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("select count(t) > 0 from Transaction t where t.account.id = :accountId")
    boolean hasTransactions(@Param("accountId") Long accountId);

    @Query("select count(g) > 0 from Goal g where g.account.id = :accountId")
    boolean hasGoals(@Param("accountId") Long accountId);

    /**
     * Income and expense totals per account, for many accounts in ONE query.
     *
     * The sum happens in the database (SUM + GROUP BY), not in Java: we never load
     * thousands of transactions into memory just to add them up.
     *
     * This is JPQL (queries over entities, not tables). "select new ..." builds an
     * AccountTotals record for each row of the result.
     */
    @Query("""
            select new com.portfolio.finance.account.AccountTotals(
                t.account.id,
                sum(case when t.category.type = com.portfolio.finance.category.CategoryType.INCOME
                         then t.amount end),
                sum(case when t.category.type = com.portfolio.finance.category.CategoryType.EXPENSE
                         then t.amount end))
            from Transaction t
            where t.account.id in :accountIds
            group by t.account.id
            """)
    List<AccountTotals> sumTransactionsByAccount(@Param("accountIds") Collection<Long> accountIds);
}
