package com.portfolio.finance.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    /*
     * Avoiding the N+1 problem.
     *
     * Without @EntityGraph, listing 20 transactions runs 1 query for the transactions and then,
     * because account and category are LAZY, 1 extra query per different account/category
     * when the response is built: up to 1 + 20 + 20 queries.
     *
     * @EntityGraph tells JPA to bring account and category in the SAME query with a JOIN.
     * This override is the one used by the filtered list (TransactionSpecifications).
     */
    @Override
    @EntityGraph(attributePaths = {"account", "category"})
    Page<Transaction> findAll(Specification<Transaction> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"account", "category"})
    Optional<Transaction> findById(Long id);
}
