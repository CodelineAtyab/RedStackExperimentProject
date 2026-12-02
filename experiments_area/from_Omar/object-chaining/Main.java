public class Main {
    public static void main(String[] args) {
        String chainedResult = new DrinkOrder("Iced Latte")
                .setSize("large")
                .setShots(2)
                .setNotes("extra ice")
                .describe();

        DrinkOrder manualOrder = new DrinkOrder("Iced Latte");
        manualOrder.setSize("large");
        manualOrder.setShots(2);
        manualOrder.setNotes("extra ice");
        String nonChainedResult = manualOrder.describe();

        System.out.println("--- Chained ---");
        System.out.println(chainedResult);

        System.out.println("--- Not chained ---");
        System.out.println(nonChainedResult);
    }
}