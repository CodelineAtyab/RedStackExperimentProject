package org.example;

// Nobody in this system is "just a person" - everyone is a Customer, an Employee, or a Manager.
// So Person only exists to be extended, and is marked abstract.
public abstract class Person {

    private final String id;
    private final String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // A finished (non-abstract) method: every subclass gets this for free.
    public void introduce() {
        System.out.println("Hi, I am " + name);
    }

    // An abstract method: Person does not know its own role, so each subclass must say.
    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
