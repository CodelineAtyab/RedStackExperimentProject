package com.redstack.feedbackcrudcustomerlink.model;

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

    @ManyToOne
    @JoinColumn(name = "customer_id")
    public Customer customer;

    @Enumerated(EnumType.STRING)
    public FeedbackType type;

    public Feedback() {
    }

    public Feedback(String message, Customer customer, FeedbackType type) {
        this.message = message;
        this.customer = customer;
        this.type = type;
    }
}
