package com.example.employee_api.repository;

import java.util.List;

import com.example.employee_api.Model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    @Query("SELECT feedback FROM Feedback feedback WHERE feedback.customer.id = :customerId")
    List<Feedback> findFeedbackForCustomer(@Param("customerId") String customerId);
}
