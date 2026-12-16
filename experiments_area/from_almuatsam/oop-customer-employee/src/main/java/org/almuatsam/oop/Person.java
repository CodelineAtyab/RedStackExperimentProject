package org.almuatsam.oop;

/** Abstract base class: shared state and behaviour, but it cannot be instantiated. */
public abstract class Person {

    private final String id;
    private final String name;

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

    /** Prints "Hi, I am <name>" without a line break so Main can append the role on the same line. */
    public void introduce() {
        System.out.print("Hi, I am " + name);
    }

    /** Every subclass must say what it is. */
    public abstract String getRole();
}
