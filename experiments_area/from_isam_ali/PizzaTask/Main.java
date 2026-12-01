public class Main {
    public static void main(String[] args) {

        System.out.println("--- Chained ---");
        String chained = new Pizza("Margherita")
//                .setSize("large")
//                .setCrust("thin")
//                .setSlices(8)
                .describe();
        System.out.println(chained);

        System.out.println("--- Not chained ---");
        Pizza pizza = new Pizza("Margherita");
//        pizza.setSize("large");
//        pizza.setCrust("thin");
//        pizza.setSlices(8);
        String notChained = pizza.describe();
        System.out.println(notChained);
    }
}