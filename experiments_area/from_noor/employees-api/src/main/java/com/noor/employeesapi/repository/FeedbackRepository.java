
package com.noor.employeesapi.repository;

import com.noor.employeesapi.model.Feedback;
import com.noor.employeesapi.enums.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("SELECT f FROM Feedback f WHERE f.byCustomer.id = :customerId")
    List<Feedback> findByByCustomer_Id(@Param("customerId") String customerId);

    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findFeedbackByType(@Param("type") FeedbackType type);

    @Query("SELECT f FROM Feedback f WHERE f.byCustomer.name = :name")
    List<Feedback> findFeedbackByCustomerName(@Param("name") String name);
}
