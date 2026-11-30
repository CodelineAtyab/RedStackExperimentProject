public class DrinkOrder {
    private String drinkName;
    private String size;
    private int shots;
    private String notes;

    public DrinkOrder(String drinkName) {
        this.drinkName = drinkName;
        this.size = "medium";
        this.shots = 1;
        this.notes = "none";
    }

    public DrinkOrder setSize(String size) {
        this.size = size;
        return this;
    }

    public DrinkOrder setShots(int shots) {
        this.shots = shots;
        return this;
    }

    public DrinkOrder setNotes(String notes) {
        this.notes = notes;
        return this;
    }

    public String describe() {
        return drinkName + " (" + size + ", " + shots + " shots, notes: " + notes + ")";
    }
}