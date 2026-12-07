package com.example.employee_api.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "api_customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    @Column(name = "customer_name")
    public String name;

    @JsonIgnore
    @Column(name = "profile_username", unique = true)
    public String profileUsername;

    public Customer() {
    }
}