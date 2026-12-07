package com.example.employee_api.repository;

import java.util.List;

import com.example.employee_api.Model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findByCustomer_Id(String customerId);

    void deleteByCustomer_Id(String customerId);
}
