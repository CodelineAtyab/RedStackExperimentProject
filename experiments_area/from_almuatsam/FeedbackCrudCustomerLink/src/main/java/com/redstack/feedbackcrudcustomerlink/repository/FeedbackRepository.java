package com.redstack.feedbackcrudcustomerlink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redstack.feedbackcrudcustomerlink.model.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByCustomer_Id(String customerId);

    boolean existsByCustomer_Id(String customerId);
}
