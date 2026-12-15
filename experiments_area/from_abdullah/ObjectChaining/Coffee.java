public class Coffee {

    private String name;
    private String size;
    private int sugar;
    private double price;

    public Coffee(String name) {
        this.name = name;
    }

    public Coffee setSize(String size) {
        this.size = size;
        return this;
    }

    public Coffee setSugar(int sugar) {
        this.sugar = sugar;
        return this;
    }

    public Coffee setPrice(double price) {
        this.price = price;
        return this;
    }

    public String describe() {
        return name + ", size: " + size
                + ", sugar: " + sugar
                + ", price: OMR " + price;
    }

    public void printName() {
        System.out.println(name);
    }
}