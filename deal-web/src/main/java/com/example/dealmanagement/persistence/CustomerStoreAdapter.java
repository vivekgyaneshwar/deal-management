package com.example.dealmanagement.persistence;

import com.example.dealmanagement.domain.Customer;
import com.example.dealmanagement.service.CustomerStore;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CustomerStoreAdapter implements CustomerStore {
    private final CustomerRepository repository;

    public CustomerStoreAdapter(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override public Customer save(Customer customer) { return repository.save(customer); }
    @Override public Optional<Customer> findById(Long id) { return repository.findById(id); }
    @Override public List<Customer> findAll() { return repository.findAll(); }
}
