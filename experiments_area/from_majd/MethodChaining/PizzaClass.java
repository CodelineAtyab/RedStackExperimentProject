public class PizzaClass{

    private String name, crustType, size, topping;
    private int quantity;

    public PizzaClass(String name){

        this.name=name;
    }

    public PizzaClass setSize(String size){
        this.size=size;

        return this;
    }

    public PizzaClass setCrust(String crustType){
        this.crustType=crustType;

        return this;
    }


    public PizzaClass addTopping(String topping){
        this.topping=topping;
        return this;
    }


    public String describe(){

        return name+", "+crustType+", "+topping;
    }

    // public void testFunction()
    // {
    //     System.out.println("Returning a test function");

    //     return this;
    // }


}
