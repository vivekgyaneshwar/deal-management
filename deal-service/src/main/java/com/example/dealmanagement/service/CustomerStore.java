package com.example.dealmanagement.service;

import com.example.dealmanagement.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerStore {
    Customer save(Customer customer);
    Optional<Customer> findById(Long id);
    List<Customer> findAll();
}
