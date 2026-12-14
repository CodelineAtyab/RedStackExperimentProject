package com.SpringCustomer.feedback.repository;

import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("select f.message from Feedback f")
    List<String> getAllComments();

    @Query("select f from Feedback f where f.type = :type")
    List<Feedback> getFeedbackByType(@Param("type") FeedbackType type);

    @Query("select f from Feedback f where f.customer.name = :name")
    List<Feedback> getAllFeedbackBySpecificCustomer(@Param("name") String name);

}