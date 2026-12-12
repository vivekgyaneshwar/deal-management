package com.example.dealmanagement.persistence;

import com.example.dealmanagement.domain.Deal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DealRepository extends JpaRepository<Deal, Long> {
}
