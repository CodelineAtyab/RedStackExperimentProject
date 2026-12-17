package com.example.OracleJPA.model;

import com.example.OracleJPA.enums.FeedbackType;
import jakarta.persistence.*;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String message;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    private FeedbackType type;

    public Feedback() {
    }

    public Feedback(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customer = new Customer(customerId, null);
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        if (customer == null) {
            return null;
        }
        return customer.getId();
    }

    public Customer getCustomer() {
        return customer;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setCustomerId(String customerId) {
        this.customer = new Customer(customerId, null);
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}
