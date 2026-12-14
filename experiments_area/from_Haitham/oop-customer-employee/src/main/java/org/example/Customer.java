package org.example;

public class Customer extends Person implements Notifiable{
    public Customer(String id, String name) {
        super(id, name);
    }

    public String getRole(){
        return "Customer";
    }
    @Override
    public void notify(String msg) {
        System.out.println("[to " + name + "] " + msg);
    }

}
