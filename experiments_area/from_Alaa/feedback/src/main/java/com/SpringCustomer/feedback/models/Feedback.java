package com.SpringCustomer.feedback.models;

import com.SpringCustomer.feedback.enums.FeedbackType;
import jakarta.persistence.*;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "feedback_comment")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    private FeedbackType type;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // Default constructor
    public Feedback() {
    }

    // Parameterized constructor
    public Feedback(String message, FeedbackType type, Customer customer) {
        this.message = message;
        this.type = type;
        this.customer = customer;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public FeedbackType getType() {
        return type;
    }

    public Customer getCustomer() {
        return customer;
    }

    // Setters
    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }


}