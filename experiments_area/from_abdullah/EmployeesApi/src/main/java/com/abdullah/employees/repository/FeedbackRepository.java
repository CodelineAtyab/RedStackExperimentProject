package com.abdullah.employees.repository;

import com.abdullah.employees.Feedback;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findByCustomer_Id(String customerId);

    boolean existsByCustomer_Id(String customerId);
}
