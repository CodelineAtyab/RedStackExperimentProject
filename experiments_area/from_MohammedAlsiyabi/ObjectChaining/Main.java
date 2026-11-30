public class Main {
    public static void main(String[] args) {
        System.out.println("--- Chained ---");
        String chained = new Pizza("Margherita").setSize("large").setCrust("thin").setToppingCount(2).describe();
        System.out.println(chained);

        System.out.println("--- Not chained ---");
        Pizza pizza = new Pizza("Margherita");
        pizza.setSize("large");
        pizza.setCrust("thin");
        pizza.setToppingCount(2);
        System.out.println(pizza.describe());
    }
}