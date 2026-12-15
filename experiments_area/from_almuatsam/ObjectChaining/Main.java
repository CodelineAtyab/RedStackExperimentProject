public class Main {
    public static void main(String[] args) {
        Coffee first = new Coffee("Latte");
        first.setName("Cappuccino").setSugarSpoons(2).setPrice(1.5);

        Coffee second = new Coffee("Latte");
        second.setName("Cappuccino");
        second.setSugarSpoons(2);
        second.setPrice(1.5);

        System.out.println(first.describe());
        System.out.println(second.describe());

        String expected = "Cappuccino | sugar: 2 | price: 1.5";
        System.out.println("first matches expected: " + expected.equals(first.describe()));
        System.out.println("second matches expected: " + expected.equals(second.describe()));
        System.out.println("both equal: " + first.describe().equals(second.describe()));
    }
}
