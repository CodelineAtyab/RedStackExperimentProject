package com.reddesk.oop;

public abstract class Person {

    protected String id;
    protected String name;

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

    public void introduce() {
        System.out.println("Hi, I am " + name);
    }

    public abstract String getRole();
}
