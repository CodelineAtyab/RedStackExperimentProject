package com.redDesk;

public class Customer extends Person implements Notifiable {

    public Customer(int id, String name) {
        super(id, name);
    }

    @Override
    public void notify(String message) {
        System.out.println("Customer " + getName() + " received: " + message);
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
