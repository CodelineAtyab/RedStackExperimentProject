public  class Pizza {
    private String name;
    private String Size;
    private String crust;
    private double price;
    private int num;

    public Pizza(String name, String size, String crust, double price,int num) {
        this.name = name;
        this.Size = size;
        this.crust = crust;
        this.price = price;
        this.num = num;
    }

    public Pizza setname(String name) {
        this.name=name;
        return this;
    }

    public Pizza setsize(String Size) {
        this.Size=Size;
        return this;
    }
    public Pizza setcrust(String crust) {
        this.crust=crust;
        return this;
    }
    public Pizza setprice(double price) {
        this.price=price;
        return this;
    }

    public Pizza setnum(int num){
        this.num=num;
        return this;
    }

    public String describe(){
        return "%s, %s, %s, %.1f OMR, %d".formatted(name,Size,crust,price,num);
    }
}