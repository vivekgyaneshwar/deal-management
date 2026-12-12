package com.example.dealmanagement.service;

import com.example.dealmanagement.domain.Deal;

import java.util.List;
import java.util.Optional;

public interface DealStore {
    Deal save(Deal deal);
    Optional<Deal> findById(Long id);
    List<Deal> findAll();
}
