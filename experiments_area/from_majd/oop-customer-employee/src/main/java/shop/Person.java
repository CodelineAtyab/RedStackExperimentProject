package shop;

public abstract class Person {
    String id;
    String name;

    public Person(String id, String name){

        this.id=id;
        this.name=name;
    }

    public void introduce(){
        System.out.println("Hi, I'm "+name);
    }


    public abstract String getRole();

}
