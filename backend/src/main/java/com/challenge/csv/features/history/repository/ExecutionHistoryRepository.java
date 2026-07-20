package com.challenge.csv.features.history.repository;

import com.challenge.csv.features.history.model.ExecutionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for ExecutionHistory entries.
 */
@Repository
public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, String> {

    List<ExecutionHistory> findAllByOrderByExecutedAtDesc();

    List<ExecutionHistory> findByStrategyNameOrderByExecutedAtDesc(String strategyName);
}
