package com.example.dealmanagement.service;

import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.domain.Deal;
import com.example.dealmanagement.domain.DealStage;

import java.math.BigDecimal;
import java.util.List;

public class DealService {
    private final DealStore deals;
    private final CustomerStore customers;

    public DealService(DealStore deals, CustomerStore customers) {
        this.deals = deals;
        this.customers = customers;
    }

    public Deal create(String title, BigDecimal amount, Long customerId, String manager) {
        if (title == null || title.isBlank() || amount == null || amount.signum() <= 0
                || manager == null || manager.isBlank()) {
            throw new IllegalArgumentException("Title, positive amount, and relationship manager are required");
        }
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        return deals.save(new Deal(title.trim(), amount, customer, manager));
    }

    public Deal transition(Long dealId, DealStage nextStage) {
        Deal deal = deals.findById(dealId)
                .orElseThrow(() -> new IllegalArgumentException("Deal not found: " + dealId));
        boolean allowed = switch (deal.getStage()) {
            case DRAFT -> nextStage == DealStage.SUBMITTED;
            case SUBMITTED -> nextStage == DealStage.UNDER_REVIEW;
            case UNDER_REVIEW -> nextStage == DealStage.APPROVED || nextStage == DealStage.REJECTED;
            case APPROVED, REJECTED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Cannot move deal from " + deal.getStage() + " to " + nextStage);
        }
        deal.setStage(nextStage);
        return deals.save(deal);
    }

    public List<Deal> findAll() {
        return deals.findAll();
    }
}
