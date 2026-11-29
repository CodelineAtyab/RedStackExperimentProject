public class Main{
    //Adding a comment
    public static void main(String[] args){
        Pizza pizza = new Pizza(
                .setname("Margherita")
                .setsize("Large")
                .setcrust("Thin")
                .setprice(3.5)
                .setnum(1);
        System.out.println("--- )
                Chained ---");
        System.out.println(pizza.describe());

        Pizza pizza2 = new Pizza();

        pizza2.setname("Margherita");
        pizza2.setsize("Large");
        pizza2.setcrust("Thin");
        pizza2.setprice(3.5);
        pizza2.setnum(1);

        System.out.println("--- Not chained ---");
        System.out.println(pizza2.describe());

    }
}