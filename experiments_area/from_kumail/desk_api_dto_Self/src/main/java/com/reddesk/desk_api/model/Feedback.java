package com.reddesk.desk_api.model;

import com.reddesk.desk_api.enums.FeedbackType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    @Column(name = "feedback_message")
    public String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    public FeedbackType type;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    public Customer customer;

    public Feedback() {
    }

    public Feedback(String message, FeedbackType type, Customer customer) {
        this.message = message;
        this.type = type;
        this.customer = customer;
    }
}
