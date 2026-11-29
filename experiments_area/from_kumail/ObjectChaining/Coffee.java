public class Coffee {

    private String name;
    private String size;
    private String milk;
    private int sugar;

    public Coffee(String name) {
        this.name = name;
    }

    public Coffee setSize(String size) {
        this.size = size;
        return this;
    }

    public Coffee setMilk(String milk) {
        this.milk = milk;
        return this;
    }

    public Coffee setSugar(int sugar) {
        this.sugar = sugar;
        return this;
    }

    public String describe() {
        return "Coffee: " + name + ", Size: " + size + ", Milk: " + milk + ", Sugar: " + sugar;
    }
}