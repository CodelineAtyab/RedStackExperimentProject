package com.reddesk.desk_api.repository;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE LOWER(f.customer.name) = LOWER(:name)")
    List<Feedback> findByCustomerName(@Param("name") String name);
}
