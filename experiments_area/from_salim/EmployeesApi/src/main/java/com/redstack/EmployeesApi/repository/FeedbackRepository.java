package com.redstack.EmployeesApi.repository;

import com.redstack.EmployeesApi.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findByCustomer_Id(String customerId);

    void deleteByCustomer_Id(String customerId);
}