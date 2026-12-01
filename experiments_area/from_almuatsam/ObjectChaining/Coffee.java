public class Coffee {
    private String name;
    private int sugarSpoons;
    private double price;

    public Coffee(String name) {
        this.name = name;
    }

    public Coffee setName(String name) {
        this.name = name;
        return this;
    }

    public Coffee setSugarSpoons(int sugarSpoons) {
        this.sugarSpoons = sugarSpoons;
        return this;
    }

    public Coffee setPrice(double price) {
        this.price = price;
        return this;
    }

    public String describe() {
        return name + " | sugar: " + sugarSpoons + " | price: " + price;
    }
}
