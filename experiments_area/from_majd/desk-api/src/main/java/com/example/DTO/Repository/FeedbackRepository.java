package com.example.DTO.Repository;

import com.example.DTO.Feedback;
import com.example.DTO.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {



    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE f.byCustomer.name = :name")
    List<Feedback> findByCustomerName(@Param("name") String name);
}