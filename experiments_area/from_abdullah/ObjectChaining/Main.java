public class Main {

    public static void main(String[] args) {

        System.out.println("--- Chained ---");

        String firstOrder = new Coffee("Latte").setSize("Large").setSugar(2).setPrice(2.5).describe();

        System.out.println(firstOrder);

        System.out.println("--- Not chained ---");

        Coffee secondOrder = new Coffee("Latte");
        secondOrder.setSize("Large");
        secondOrder.setSugar(2);
        secondOrder.setPrice(2.5);

        System.out.println(secondOrder.describe());

        // new Coffee("Latte").printName().setSugar(2);
    }
}