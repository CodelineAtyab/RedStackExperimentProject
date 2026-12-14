package Advanced.JPAOOPSQL.repository;

import Advanced.JPAOOPSQL.enums.FeedbackType;
import Advanced.JPAOOPSQL.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    // find all feedback records by their type
    @Query("SELECT f FROM Feedback f WHERE f.type = :type")
    List<Feedback> findByType(@Param("type") FeedbackType type);


    // Find feedback records using the customer name through the customer relationship
    @Query("SELECT f FROM Feedback f WHERE f.customer.name = :name")
    List<Feedback> findByCustomerName(@Param("name") String name);

}
