package com.redDesk;

public abstract class Person {
    private int id;
    private String name;

    public Person (int id, String name){
        this.id=id;
        this.name=name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void introduce(){
        System.out.println("Hi, I am "+ this.name);
    }
    public abstract String getRole();
}
