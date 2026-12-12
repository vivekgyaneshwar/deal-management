package com.example.dealmanagement.web;

import com.example.dealmanagement.domain.Deal;
import com.example.dealmanagement.domain.DealStage;
import com.example.dealmanagement.service.DealService;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/deals")
public class DealController {
    private final DealService deals;

    public DealController(DealService deals) {
        this.deals = deals;
    }

    @GetMapping
    public List<Deal> list() {
        return deals.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('RELATIONSHIP_MANAGER')")
    public Deal create(@RequestBody DealRequest request, Authentication authentication) {
        return deals.create(request.title(), request.amount(), request.customerId(), authentication.getName());
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('RELATIONSHIP_MANAGER')")
    public Deal submit(@PathVariable Long id) {
        return deals.transition(id, DealStage.SUBMITTED);
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasRole('CREDIT_OFFICER')")
    public Deal startReview(@PathVariable Long id) {
        return deals.transition(id, DealStage.UNDER_REVIEW);
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasRole('CREDIT_OFFICER')")
    public Deal decide(@PathVariable Long id, @RequestBody TransitionRequest request) {
        if (request.stage() != DealStage.APPROVED && request.stage() != DealStage.REJECTED) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
        return deals.transition(id, request.stage());
    }

    public record DealRequest(String title, BigDecimal amount, Long customerId) {}
    public record TransitionRequest(DealStage stage) {}
}
