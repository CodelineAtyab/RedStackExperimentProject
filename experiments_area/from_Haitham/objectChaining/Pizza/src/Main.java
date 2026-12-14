public class Main {
    public static void main(String[] args) {
        System.out.println("--- Chained ---");
        String pizza = new Pizza("ChainedPizza").setNum(2).setSize("Large").describe();
        System.out.println(pizza);

        System.out.println("\n--- Not chained ---");
        Pizza pizza2 = new Pizza("NotChainedPizza");
        pizza2.setNum(3);
        pizza2.setSize("Small");
        System.out.println(pizza2.describe());
    }
}