package com.example.employee_api.repository;

import java.util.List;

import com.example.employee_api.Model.Feedback;
import com.example.employee_api.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    // JPQL uses the Feedback entity and its Java field names.
    @Query("SELECT feedback FROM Feedback feedback WHERE feedback.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);

    // Navigate the entity relationship to filter by the customer's name.
    @Query("SELECT feedback FROM Feedback feedback WHERE feedback.customer.name = :customerName")
    List<Feedback> findByCustomerName(@Param("customerName") String customerName);

    @Query("SELECT feedback FROM Feedback feedback WHERE feedback.customer.id = :customerId")
    List<Feedback> findFeedbackForCustomer(@Param("customerId") String customerId);
}
