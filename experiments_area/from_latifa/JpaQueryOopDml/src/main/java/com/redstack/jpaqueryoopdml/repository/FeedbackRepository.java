package com.redstack.jpaqueryoopdml.repository;

import com.redstack.jpaqueryoopdml.model.Feedback;
import com.redstack.jpaqueryoopdml.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    // Deletes feedback linked to a specific customer ID
    @Modifying
    @Query("DELETE FROM Feedback f WHERE f.customer.id = :customerId")
    void deleteByCustomer_Id(@Param("customerId") String customerId);

    // Find all feedback of one type
    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findFeedbacksByType(@Param("type") FeedbackType type);

    // Find feedback using the linked customer's name
    @Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
    List<Feedback> findFeedbacksByCustomerName(@Param("name") String name);
}