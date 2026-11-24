package com.portfolio.finance.transaction;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.category.Category;
import com.portfolio.finance.category.CategoryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * A single income or expense.
 *
 * Relationships: many transactions belong to one account and one category (@ManyToOne).
 * In the database this is just the account_id / category_id columns; in Java, JPA gives us
 * the whole Account and Category objects.
 *
 * FetchType.LAZY: Account and Category are only loaded from the database when they are
 * actually used. @ManyToOne is EAGER by default in JPA, which silently loads them on every
 * query, so it is a good habit to always declare LAZY and fetch explicitly when needed
 * (see TransactionRepository).
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /** Business date: the day the money moved. */
    @Column(name = "occurred_on", nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Transaction() {
    }

    public Transaction(String description, BigDecimal amount, LocalDate date, Account account, Category category) {
        this.description = description.trim();
        this.amount = amount;
        this.date = date;
        this.account = account;
        this.category = category;
        this.createdAt = Instant.now();
    }

    public void update(String description, BigDecimal amount, LocalDate date, Account account, Category category) {
        this.description = description.trim();
        this.amount = amount;
        this.date = date;
        this.account = account;
        this.category = category;
    }

    /** Income or expense is not stored: it always comes from the category (see ADR 004). */
    public CategoryType getType() {
        return category.getType();
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public Account getAccount() {
        return account;
    }

    public Category getCategory() {
        return category;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
