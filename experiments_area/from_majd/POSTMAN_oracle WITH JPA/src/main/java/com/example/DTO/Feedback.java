package com.example.DTO;

import jakarta.persistence.*;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    @Column(name = "feedback_comment")
    public String comment;
    @Enumerated(EnumType.STRING)
    public FeedbackType type;
    public String belongsToId;
}