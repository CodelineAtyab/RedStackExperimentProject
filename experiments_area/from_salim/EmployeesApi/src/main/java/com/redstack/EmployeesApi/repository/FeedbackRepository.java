package com.redstack.EmployeesApi.repository;

import com.redstack.EmployeesApi.enums.FeedbackType;
import com.redstack.EmployeesApi.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findByCustomer_Id(String customerId);

    void deleteByCustomer_Id(String customerId);

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findAllByType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE LOWER(f.customer.name) = LOWER(:name)")
    List<Feedback> findAllByCustomerName(@Param("name") String name);
}