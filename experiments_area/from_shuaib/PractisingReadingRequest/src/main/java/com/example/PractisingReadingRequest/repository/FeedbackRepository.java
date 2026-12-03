package com.example.PractisingReadingRequest.repository;

import com.example.PractisingReadingRequest.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, String> { }