public class PizzaMain{

    public static void main(String[] args){

        PizzaClass pizza=new PizzaClass("Margherita");

        System.out.println("--Chained--");
        pizza.setSize("Large").setCrust("Thin crust").addTopping("NONE").testFunction();

        System.out.println(pizza.describe());

        PizzaClass pClass=new PizzaClass("Margherita");

        System.out.println("--Not Chained--");

        pizza.setSize("Large");
        pizza.setCrust("thin crust");
        pizza.addTopping("none");
        System.out.println(pizza.describe());


    }

}