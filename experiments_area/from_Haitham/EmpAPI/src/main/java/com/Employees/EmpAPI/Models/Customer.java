package com.Employees.EmpAPI.Models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.List;

@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;
    public String name;

    @Column(name = "profile_key", unique = true)
    private String profileKey;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.REMOVE)
    private List<Feedback> feedback;

    public Customer(String id, String name) {
        this(id, name, null);
    }

    public Customer(String id, String name, String profileKey) {
        this.id = id;
        this.name = name;
        this.profileKey = profileKey;
    }

    public Customer() {

    }


    public String id() {
        return this.id;
    }

}
