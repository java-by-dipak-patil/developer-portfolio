package com.portfolio.portfolio_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Base class for entities that track createdAt / updatedAt.
 * Its fields become columns of each subclass's own table.
 */
@MappedSuperclass
public abstract class Auditable {

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = now();
    }

    // PostgreSQL timestamp(6) stores microseconds. Linux clocks provide nanoseconds,
    // so truncate here to keep the in-memory value identical to what is stored.
    private static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
