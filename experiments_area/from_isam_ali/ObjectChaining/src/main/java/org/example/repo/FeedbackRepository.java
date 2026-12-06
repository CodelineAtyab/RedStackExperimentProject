
package org.example.repo;

import java.util.List;

import org.example.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository
        extends JpaRepository<Feedback, String> {

    List<Feedback> findByCustomer_Id(String customerId);
}
