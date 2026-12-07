package org.example;

//inherits the customer information from person class and implements notifiable to receives message
public class customer extends person implements notifiable{

    public customer(String id, String name) {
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

