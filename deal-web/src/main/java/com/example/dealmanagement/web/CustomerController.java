package com.example.dealmanagement.web;

import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customers;
    private final CircuitBreakerControllerService circuitBreaker;

    public CustomerController(CustomerService customers, CircuitBreakerControllerService circuitBreaker) {
        this.customers = customers;
        this.circuitBreaker = circuitBreaker;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        // return circuitBreaker.executeWithCircuitBreaker(customers::findAll);
        return null;
    }

    @PostMapping
    @PreAuthorize("hasRole('RELATIONSHIP_MANAGER')")
    public ResponseEntity<?> create(@RequestBody CustomerRequest request) {
        return circuitBreaker.executeWithCircuitBreaker(
                () -> customers.create(request.name(), request.company(), request.email(), request.phone()));
    }

    public record CustomerRequest(String name, String company, String email, String phone) {}
}
