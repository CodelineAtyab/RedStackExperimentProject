package com.jpa.Query.repository;

import com.jpa.Query.enums.FeedbackType;
import com.jpa.Query.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> getFeedbackByType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
    List<Feedback> getFeedbackByCustomerName(@Param("name") String name);
}