public class  Pizza {


    private String name;
    private String size;
    private String crust;
    private int slices;

    public Pizza(String name) {
        this.name = name;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public void setCrust(String crust) {
        this.crust = crust;

    }

    public void setSlices(int slices) {
        this.slices = slices;
    }

    public String describe() {
        return name + ", " + size + ", " + crust + " crust, " + slices + " slices";
    }


}