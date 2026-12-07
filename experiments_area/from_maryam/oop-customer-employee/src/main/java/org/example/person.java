package org.example;

public abstract class person {

    private String id;
    private String name;

    public person(String id, String name){

        this.id =id;
        this.name= name;
    }

    public void introduce(){
        System.out.println("Hi, I am " + name);

    }

    public  abstract String getRole();

    public String getName(){
        return name;
    }
}
