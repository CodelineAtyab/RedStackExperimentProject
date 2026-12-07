package com.example.DTO;

import jakarta.persistence.*;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import com.example.DTO.Customer;

@Entity
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    @Column(name = "feedback_comment")
    public String comment;
    @Enumerated(EnumType.STRING)
    public FeedbackType type;
    @ManyToOne
    @JoinColumn(name = "by_customer_id")
    public Customer byCustomer;
    public String belongsToId;

    public Customer getByCustomer() {
        return byCustomer;
    }

    public void setByCustomer(Customer byCustomer) {
        this.byCustomer = byCustomer;
    }
}