public class Pizza {
    private String name;
    private String size;
    private String crust;
    private int toppingCount;

    public Pizza(String name) {
        this.name = name;
    }

    public Pizza setSize(String size) {
        this.size = size;
        return this;
    }

    public Pizza setCrust(String crust) {
        this.crust = crust;
        return this;
    }

    public Pizza addTopping() {
        this.toppingCount++;
        return this;
    }

    public String describe() {
        return name + ", " + size + ", " + crust + " crust, " + toppingCount + " extra toppings";
    }

    public void setNote(String note) {

    }
}