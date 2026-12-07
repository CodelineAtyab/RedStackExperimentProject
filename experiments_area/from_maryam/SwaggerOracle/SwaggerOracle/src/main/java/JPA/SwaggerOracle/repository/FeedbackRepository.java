
package JPA.SwaggerOracle.repository;

import JPA.SwaggerOracle.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> {
}
