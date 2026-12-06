package com.abdullah.employees;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees_api_customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "customer_id", length = 36)
    public String id;

    @Column(name = "customer_name", nullable = false)
    public String name;

    @Column(name = "practice_key", unique = true, length = 10)
    private String practiceKey;

    public Customer() {}

    public Customer(String practiceKey, String name) {
        this.practiceKey = practiceKey;
        this.name = name;
    }
}
