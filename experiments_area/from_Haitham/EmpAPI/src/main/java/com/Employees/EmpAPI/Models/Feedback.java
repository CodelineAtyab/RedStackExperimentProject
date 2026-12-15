package com.Employees.EmpAPI.Models;

import com.Employees.EmpAPI.enums.FeedbackType;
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
    private String id;

    @Column(name = "feedback_message")
    private String message;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    private FeedbackType type;

    protected Feedback() {
    }

    public Feedback(String id, String message, Customer customer, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customer = customer;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        return customer == null ? null : customer.id;
    }

    public FeedbackType getType() {
        return type;
    }

    public void update(String message, FeedbackType type) {
        this.message = message;
        this.type = type;
    }
}
