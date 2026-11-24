package com.portfolio.finance.goal;

import com.portfolio.finance.account.Account;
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
 * A savings goal, e.g. "save R$ 15,000 for an emergency reserve by June 2027".
 *
 * The goal follows the balance of one account (ADR 006): if the Emergency Fund account
 * has R$ 10,000, the "Emergency reserve" goal is 66% done.
 */
@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal targetAmount;

    @Column(nullable = false)
    private LocalDate deadline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Goal() {
    }

    public Goal(String name, BigDecimal targetAmount, LocalDate deadline, Account account) {
        this.name = name.trim();
        this.targetAmount = targetAmount;
        this.deadline = deadline;
        this.account = account;
        this.createdAt = Instant.now();
    }

    public void update(String name, BigDecimal targetAmount, LocalDate deadline, Account account) {
        this.name = name.trim();
        this.targetAmount = targetAmount;
        this.deadline = deadline;
        this.account = account;
    }

    /**
     * Domain logic lives with the data it uses: the goal knows how to measure its own progress.
     * The service only provides what the goal cannot know by itself (the balance and today's date).
     */
    public GoalProgress progress(BigDecimal accountBalance, LocalDate today) {
        return GoalProgress.calculate(targetAmount, accountBalance, deadline, today);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public Account getAccount() {
        return account;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
