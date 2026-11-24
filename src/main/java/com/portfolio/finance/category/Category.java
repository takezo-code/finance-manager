package com.portfolio.finance.category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * JPA entity.
 * - No public setters: state only changes through meaningful methods (update).
 * - The no-args constructor is protected because only Hibernate needs it.
 * - The entity never leaves the service layer; the controller works with DTOs.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CategoryType type;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Category() {
    }

    public Category(String name, CategoryType type) {
        this.name = name.trim();
        this.type = type;
        this.createdAt = Instant.now();
    }

    public void update(String name, CategoryType type) {
        this.name = name.trim();
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CategoryType getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
