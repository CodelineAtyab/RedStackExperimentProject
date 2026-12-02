public class Main {
    public static void main(String[] args) {
        System.out.println("--- Chained ---");
        String chained = new Pizza("Margherita")
                .setSize("large")
                .setCrust("thin")
                .addTopping()
                .addTopping()
                .describe();
        System.out.println(chained);

        System.out.println("--- Not chained ---");
        Pizza pizza = new Pizza("Margherita");
        pizza.setSize("large");
        pizza.setCrust("thin");
        pizza.addTopping();
        pizza.addTopping();
        String notChained = pizza.describe();
        System.out.println(notChained);

    }
}