package com.redstack.jpaqueryoopdml.model;

import com.redstack.jpaqueryoopdml.enums.FeedbackType;
import jakarta.persistence.*;

// Maps the class to a database table
@Entity
public class Feedback {

    @Id // Defines the primary key
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "feedback_comment")
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    private FeedbackType type;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    public Feedback() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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
}