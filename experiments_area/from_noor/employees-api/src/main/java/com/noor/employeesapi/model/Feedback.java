package com.noor.employeesapi.model;

import com.noor.employeesapi.enums.FeedbackType;
import jakarta.persistence.*;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer byCustomer;

    private String message;
    private int rating;

    @Enumerated(EnumType.STRING)
    private FeedbackType type;

    public Feedback() {
    }

    public Feedback(Customer byCustomer, String message, int rating, FeedbackType type) {
        this.byCustomer = byCustomer;
        this.message = message;
        this.rating = rating;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Customer getByCustomer() {
        return byCustomer;
    }

    public void setByCustomer(Customer byCustomer) {
        this.byCustomer = byCustomer;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}