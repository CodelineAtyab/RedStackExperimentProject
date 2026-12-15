package com.Employees.EmpAPI.repository;

import com.Employees.EmpAPI.Models.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.Employees.EmpAPI.enums.FeedbackType;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    List<Feedback> findAllByCustomer_Id(String customerId);
    @Query("select f from Feedback f where f.type = :type ")
    List<Feedback> findByType (@Param("type") FeedbackType type);
    @Query("select f from Feedback f where f.customer.name = :name")
    List<Feedback> feedbackbycustomername(@Param("name") String name);

}
