package com.noor.employeesapi.repository;

import com.noor.employeesapi.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByByCustomer_Id(String customerId);
}