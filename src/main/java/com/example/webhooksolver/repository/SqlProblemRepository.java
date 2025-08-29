package com.example.webhooksolver.repository;

import com.example.webhooksolver.entity.SqlProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SqlProblemRepository extends JpaRepository<SqlProblem, Long> {
    
    List<SqlProblem> findByStatus(String status);
    
    List<SqlProblem> findByStatusOrderByCreatedAtDesc(String status);
} 