package com.reddesk.desk_api.repository;

import com.reddesk.desk_api.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {
    @Query("select f.comment from Feedback f")
    List<String> getAllFeedbackComments();
}
