
public class Main {

    public static void main(String[] args) {

        System.out.println("--- Chained ---");

        String chainedOrder = new CoffeeOrder("Cappuccino")
                .setCupSize("Medium")
                .setMilkType("Almond")
                .setSugarAmount(3)
                .getOrderDetails();

        System.out.println(chainedOrder);

        System.out.println();

        System.out.println("--- Not chained ---");

        CoffeeOrder regularOrder = new CoffeeOrder("Cappuccino");

        regularOrder.setCupSize("Medium");
        regularOrder.setMilkType("Almond");
        regularOrder.setSugarAmount(3);

        System.out.println(regularOrder.getOrderDetails());
    }
}