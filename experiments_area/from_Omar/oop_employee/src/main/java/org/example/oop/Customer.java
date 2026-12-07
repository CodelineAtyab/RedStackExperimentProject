package org.example.oop;

import java.util.ArrayList;
import java.util.List;

public class Customer extends Person implements Notifiable {
    private final List<String> orders = new ArrayList<>();

    public Customer(String id, String name) {
        super(id, name);
    }

    public void placeOrder(String order) {
        orders.add(order);
    }

    public List<String> getOrders() {
        return List.copyOf(orders);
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