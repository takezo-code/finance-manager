package com.portfolio.finance.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Where money is kept: a checking account, a savings account or a physical wallet.
 *
 * The current balance is NOT stored here. It will be calculated from initialBalance
 * plus the account's transactions once Transaction exists (single source of truth).
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AccountType type;

    /** BigDecimal, never double: money needs exact decimal math (see ADR 003). */
    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Account() {
    }

    public Account(String name, AccountType type, BigDecimal initialBalance) {
        this.name = name.trim();
        this.type = type;
        this.initialBalance = initialBalance;
        this.createdAt = Instant.now();
    }

    public void update(String name, AccountType type, BigDecimal initialBalance) {
        this.name = name.trim();
        this.type = type;
        this.initialBalance = initialBalance;
    }

    /** Current balance = initial balance + income - expenses (ADR 005). */
    public BigDecimal currentBalance(AccountTotals totals) {
        return initialBalance.add(totals.net());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
