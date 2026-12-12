package com.example.dealmanagement.service;

import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.domain.Deal;
import com.example.dealmanagement.domain.DealStage;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DealServiceTest {
    @Test
    void allowsLifecycleProgressionAndRejectsSkippingStages() {
        Customer customer = new Customer("Acme", "Acme Ltd", "a@example.com", null);
        Deal deal = new Deal("Working capital", BigDecimal.valueOf(5000), customer, "rm");
        CustomerStore customerStore = new CustomerStore() {
            @Override public Customer save(Customer value) { return value; }
            @Override public Optional<Customer> findById(Long id) { return Optional.of(customer); }
            @Override public List<Customer> findAll() { return List.of(customer); }
        };
        DealService service = new DealService(new InMemoryDeals(deal), customerStore);

        assertThrows(IllegalStateException.class, () -> service.transition(1L, DealStage.APPROVED));
        assertEquals(DealStage.SUBMITTED, service.transition(1L, DealStage.SUBMITTED).getStage());
        assertEquals(DealStage.UNDER_REVIEW, service.transition(1L, DealStage.UNDER_REVIEW).getStage());
        assertEquals(DealStage.APPROVED, service.transition(1L, DealStage.APPROVED).getStage());
        assertThrows(IllegalStateException.class, () -> service.transition(1L, DealStage.REJECTED));
    }

    private static class InMemoryDeals implements DealStore {
        private final Deal deal;
        private InMemoryDeals(Deal deal) { this.deal = deal; }
        @Override public Deal save(Deal value) { return value; }
        @Override public Optional<Deal> findById(Long id) { return Optional.of(deal); }
        @Override public List<Deal> findAll() { return List.of(deal); }
    }
}
