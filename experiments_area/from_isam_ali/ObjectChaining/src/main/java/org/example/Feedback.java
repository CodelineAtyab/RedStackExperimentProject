package org.example;

import org.example.enums.FeedbackType;

import jakarta.persistence.*;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "feedback_message")
    private String message;

    @Enumerated(EnumType.STRING)
    private FeedbackType type;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    public Feedback() {
    }

    public Feedback(String id, String message, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getCustomerId() {
        return customer != null ? customer.getId() : null;
    }
}