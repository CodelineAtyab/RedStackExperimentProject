package com.example.PractisingReadingRequest.model;

import com.example.PractisingReadingRequest.enums.FeedbackType;
import jakarta.persistence.*;

@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "feedback_comment")
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type")
    private FeedbackType type;

    public Feedback() { }

    public Feedback(Customer customer, String text, FeedbackType type) {
        this.customer = customer;
        this.text = text;
        this.type = type;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customer == null ? null : customer.getId(); }
    public String getText() { return text; }
    public FeedbackType getType() { return type; }
    public void setText(String text) { this.text = text; }
    public void setType(FeedbackType type) { this.type = type; }
}