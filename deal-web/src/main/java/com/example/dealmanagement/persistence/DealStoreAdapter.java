package com.example.dealmanagement.persistence;

import com.example.dealmanagement.domain.Deal;
import com.example.dealmanagement.service.DealStore;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DealStoreAdapter implements DealStore {
    private final DealRepository repository;

    public DealStoreAdapter(DealRepository repository) {
        this.repository = repository;
    }

    @Override public Deal save(Deal deal) { return repository.save(deal); }
    @Override public Optional<Deal> findById(Long id) { return repository.findById(id); }
    @Override public List<Deal> findAll() { return repository.findAll(); }
}
