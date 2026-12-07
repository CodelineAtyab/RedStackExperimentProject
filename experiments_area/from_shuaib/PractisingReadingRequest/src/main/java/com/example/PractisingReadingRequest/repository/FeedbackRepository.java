package com.example.PractisingReadingRequest.repository;

import com.example.PractisingReadingRequest.enums.FeedbackType;
import com.example.PractisingReadingRequest.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findAllOfType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
    List<Feedback> findAllByCustomerName(@Param("name") String name);
}