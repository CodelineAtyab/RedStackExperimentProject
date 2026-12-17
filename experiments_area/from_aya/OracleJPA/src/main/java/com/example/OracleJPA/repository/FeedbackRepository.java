package com.example.OracleJPA.repository;

import com.example.OracleJPA.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
}
