package com.reddesk.desk_api.repository;

import com.reddesk.desk_api.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    List<Feedback> findByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);
}
