package com.Employees.EmpAPI.repository;

import com.Employees.EmpAPI.Models.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findAllByCustomer_Id(String customerId);

}
