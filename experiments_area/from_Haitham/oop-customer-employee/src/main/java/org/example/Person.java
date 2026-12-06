package org.example;

public abstract class Person {
    String id;
    String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }
    void introduce(){
        System.out.println("Hi, I am %s".formatted(name));
    }
    abstract String getRole();


}
