package com.redstack.swaggerjpaoracle.repository;

import com.redstack.swaggerjpaoracle.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    //Deletes feedback linked to a specific customer ID
    void deleteByCustomer_Id(String customerId);
}