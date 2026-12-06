package com.example.PractisingReadingRequest.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "customer_name")
    private String name;

    @Column(name = "customer_username", unique = true)
    private String username;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.REMOVE)
    private List<Feedback> feedbacks = new ArrayList<>();

    public Customer() { }

    public Customer(String name, String username) {
        this.name = name;
        this.username = username;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
}