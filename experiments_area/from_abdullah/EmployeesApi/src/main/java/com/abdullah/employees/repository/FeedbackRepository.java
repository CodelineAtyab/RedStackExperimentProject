package com.abdullah.employees.repository;

import com.abdullah.employees.Feedback;
import com.abdullah.employees.FeedbackType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findByCustomer_Id(String customerId);

    boolean existsByCustomer_Id(String customerId);

    @Query("select f from Feedback f where f.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);

    @Query("select f from Feedback f where lower(f.customer.name) = lower(:name)")
    List<Feedback> findByCustomerName(@Param("name") String name);
}
