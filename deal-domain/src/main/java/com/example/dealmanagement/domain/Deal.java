package com.example.dealmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "deals")
public class Deal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DealStage stage = DealStage.DRAFT;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private String relationshipManager;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Deal() {
    }

    public Deal(String title, BigDecimal amount, Customer customer, String relationshipManager) {
        this.title = title;
        this.amount = amount;
        this.customer = customer;
        this.relationshipManager = relationshipManager;
    }

    public void setStage(DealStage stage) { this.stage = stage; }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public BigDecimal getAmount() { return amount; }
    public DealStage getStage() { return stage; }
    public Customer getCustomer() { return customer; }
    public String getRelationshipManager() { return relationshipManager; }
    public Instant getCreatedAt() { return createdAt; }
}
