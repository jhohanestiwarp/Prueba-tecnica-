package com.trycore.evm.activity.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.trycore.evm.project.entity.Project;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "bac", nullable = false, precision = 19, scale = 2)
    private BigDecimal bac;

    @Column(name = "planned_progress_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal plannedProgressPercentage;

    @Column(name = "actual_progress_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal actualProgressPercentage;

    @Column(name = "actual_cost", nullable = false, precision = 19, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
