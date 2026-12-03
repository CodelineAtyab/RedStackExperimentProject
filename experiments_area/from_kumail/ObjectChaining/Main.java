public class Main {

    public static void main(String[] args) {

        System.out.println("--- Chained ---");

        String chained = new Coffee("Latte")
                .setSize("Large")
                .setMilk("Oat")
                .setSugar(2)
                .describe();

        System.out.println(chained);

        System.out.println();

        System.out.println("--- Not chained ---");

        Coffee coffee = new Coffee("Latte");
        coffee.setSize("Large");
        coffee.setMilk("Oat");
        coffee.setSugar(2);

        System.out.println(coffee.describe());
    }
}