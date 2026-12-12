package com.example.dealmanagement.web;

import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.service.CustomerService;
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

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @GetMapping
    public List<Customer> list() {
        return customers.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('RELATIONSHIP_MANAGER')")
    public Customer create(@RequestBody CustomerRequest request) {
        return customers.create(request.name(), request.company(), request.email(), request.phone());
    }

    public record CustomerRequest(String name, String company, String email, String phone) {}
}
