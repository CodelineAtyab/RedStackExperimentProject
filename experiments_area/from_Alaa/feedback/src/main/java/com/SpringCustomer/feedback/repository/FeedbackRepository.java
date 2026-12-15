package com.SpringCustomer.feedback.repository;

import com.SpringCustomer.feedback.models.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

}
