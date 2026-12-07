package com.reddesk.desk_api.model;

import com.reddesk.desk_api.enums.FeedbackType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class Feedback {
    public Feedback(String comment, FeedbackType type, Customer belongsTo) {
        this.comment = comment;
        this.type = type;
        this.byCustomer = belongsTo;
    }

    public Feedback () {}

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    @Column(name = "feedback_comment")
    public String comment;
    @Enumerated(EnumType.STRING)
    public FeedbackType type;
    @ManyToOne
    @JoinColumn(name = "customer_id")
    public Customer byCustomer;
}
