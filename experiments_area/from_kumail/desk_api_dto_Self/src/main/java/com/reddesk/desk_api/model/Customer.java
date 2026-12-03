package com.reddesk.desk_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public String id;

    public String name;

    public Customer() {
    }

    public Customer(String name) {
        this.name = name;
    }

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
