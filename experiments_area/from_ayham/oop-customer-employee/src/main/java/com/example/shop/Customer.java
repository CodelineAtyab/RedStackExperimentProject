package com.example.shop;

public class Customer extends Person implements Notifiable {
    public Customer(int id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }
}
