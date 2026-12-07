package com.example.empapi.model;

import com.example.empapi.enums.FeedbackType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "feedback")
public class Feedback {
    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "feedback_text", nullable = false)
    private String text;

    @Column(nullable = false)
    private int rating;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", nullable = false)
    private FeedbackType type;

    @Column(nullable = false)
    private boolean reviewed;

    protected Feedback() { }

    public Feedback(Customer customer, String text, int rating, FeedbackType type) {
        this.id = UUID.randomUUID().toString();
        this.customer = customer;
        this.text = text;
        this.rating = rating;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public String getCustomerId() { return customer == null ? null : customer.getId(); }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public FeedbackType getType() { return type; }
    public void setType(FeedbackType type) { this.type = type; }
    public boolean isReviewed() { return reviewed; }
    public void setReviewed(boolean reviewed) { this.reviewed = reviewed; }
}