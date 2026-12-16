package com.example.OracleJPA.repository;

import com.example.OracleJPA.enums.FeedbackType;
import com.example.OracleJPA.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("select f from Feedback f where f.type = :type")

    List<Feedback> findFeedbackByType(@Param("type") FeedbackType type);   //find all feedback --> type

    @Query("select f from Feedback f where f.customer.name = :name")
    List<Feedback> findFeedbackByCustomerName(@Param("name") String name);// Find feedback --> customer name
}