package com.portfolio.finance.goal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Same N+1 protection as TransactionRepository: the account comes in the same query. */
public interface GoalRepository extends JpaRepository<Goal, Long> {

    @Override
    @EntityGraph(attributePaths = "account")
    Page<Goal> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "account")
    Page<Goal> findByAccountId(Long accountId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "account")
    Optional<Goal> findById(Long id);
}
