package com.example.dealmanagement.web;

import com.example.dealmanagement.domain.DealStage;
import com.example.dealmanagement.service.CustomerService;
import com.example.dealmanagement.service.DealService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;

@Controller
public class PortalController {
    private final DealService deals;
    private final CustomerService customers;

    public PortalController(DealService deals, CustomerService customers) {
        this.deals = deals;
        this.customers = customers;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/users";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CREDIT_OFFICER"))) {
            return "redirect:/portal/credit-officer";
        }
        return "redirect:/portal/relationship-manager";
    }

    @GetMapping("/portal/relationship-manager")
    public String relationshipManager(Model model) {
        model.addAttribute("deals", deals.findAll());
        model.addAttribute("customers", customers.findAll());
        return "relationship-manager";
    }

    @PostMapping("/portal/relationship-manager/deals/{id}/submit")
    public String submitDeal(@PathVariable("id") Long id) {
        deals.transition(id, DealStage.SUBMITTED);
        return "redirect:/portal/relationship-manager";
    }

    @PostMapping("/portal/relationship-manager/customers")
    public String createCustomer(@RequestParam("name") String name,
                                 @RequestParam(value = "company", required = false) String company,
                                 @RequestParam("email") String email,
                                 @RequestParam(value = "phone", required = false) String phone) {
        customers.create(name, company, email, phone);
        return "redirect:/portal/relationship-manager";
    }

    @PostMapping("/portal/relationship-manager/deals")
    public String createDeal(@RequestParam("title") String title,
                             @RequestParam("amount") BigDecimal amount,
                             @RequestParam("customerId") Long customerId,
                             Authentication authentication) {
        deals.create(title, amount, customerId, authentication.getName());
        return "redirect:/portal/relationship-manager";
    }

    @GetMapping("/portal/credit-officer")
    public String creditOfficer(Model model) {
        model.addAttribute("deals", deals.findAll());
        return "credit-officer";
    }

    @PostMapping("/portal/credit-officer/deals/{id}/review")
    public String startReview(@PathVariable("id") Long id) {
        deals.transition(id, DealStage.UNDER_REVIEW);
        return "redirect:/portal/credit-officer";
    }

    @PostMapping("/portal/credit-officer/deals/{id}/decision")
    public String decide(@PathVariable("id") Long id, @RequestParam("decision") String decision) {
        DealStage stage = DealStage.valueOf(decision);
        if (stage != DealStage.APPROVED && stage != DealStage.REJECTED) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
        deals.transition(id, stage);
        return "redirect:/portal/credit-officer";
    }
}
