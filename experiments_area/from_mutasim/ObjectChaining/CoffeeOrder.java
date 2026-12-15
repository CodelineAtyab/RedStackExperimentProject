
public class CoffeeOrder {

    private String coffeeType;
    private String cupSize;
    private String milkType;
    private int sugarAmount;

    public CoffeeOrder(String coffeeType) {
        this.coffeeType = coffeeType;
    }

    public CoffeeOrder setCupSize(String cupSize) {
        this.cupSize = cupSize;
        return this;
    }

    public CoffeeOrder setMilkType(String milkType) {
        this.milkType = milkType;
        return this;
    }

    public CoffeeOrder setSugarAmount(int sugarAmount) {
        this.sugarAmount = sugarAmount;
        return this;
    }

    public String getOrderDetails() {
        return "Coffee: " + coffeeType
                + ", Size: " + cupSize
                + ", Milk: " + milkType
                + ", Sugar: " + sugarAmount;
    }
}
