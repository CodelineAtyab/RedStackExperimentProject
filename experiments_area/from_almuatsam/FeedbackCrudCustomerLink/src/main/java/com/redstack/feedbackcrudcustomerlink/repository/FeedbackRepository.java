package com.redstack.feedbackcrudcustomerlink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByCustomer_Id(String customerId);

    boolean existsByCustomer_Id(String customerId);

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findByFeedbackType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
    List<Feedback> findByCustomerName(@Param("name") String name);
}
