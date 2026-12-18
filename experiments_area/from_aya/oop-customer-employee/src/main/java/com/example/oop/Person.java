package com.example.oop;

public abstract class Person {

    private String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // introdce the person
    public void introduce() {
        System.out.println("Hi, I am " + name);
    }

    //each child class has it own role
    public abstract String getRole();
}