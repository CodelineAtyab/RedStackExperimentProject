package com.abdullah.shop;

public class Customer extends Person implements Notifiable {
    public Customer(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    public void placeOrder(String item) {
        System.out.println(getName() + " ordered " + item);
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }
}
