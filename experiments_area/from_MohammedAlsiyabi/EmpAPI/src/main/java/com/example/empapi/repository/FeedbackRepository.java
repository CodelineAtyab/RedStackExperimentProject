package com.example.empapi.repository;

import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    @Query("select f from Feedback f where f.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);

    @Query("select f from Feedback f where lower(f.customer.name) = lower(:name)")
    List<Feedback> findByCustomerName(@Param("name") String name);
}
