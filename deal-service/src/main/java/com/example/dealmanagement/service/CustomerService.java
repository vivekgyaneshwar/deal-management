package com.example.dealmanagement.service;

import com.example.dealmanagement.domain.Customer;

import java.util.List;

public class CustomerService {
    private final CustomerStore customers;

    public CustomerService(CustomerStore customers) {
        this.customers = customers;
    }

    public Customer create(String name, String company, String email, String phone) {
        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            throw new IllegalArgumentException("Customer name and email are required");
        }
        return customers.save(new Customer(name.trim(), company, email.trim(), phone));
    }

    public List<Customer> findAll() {
        return customers.findAll();
    }
}
