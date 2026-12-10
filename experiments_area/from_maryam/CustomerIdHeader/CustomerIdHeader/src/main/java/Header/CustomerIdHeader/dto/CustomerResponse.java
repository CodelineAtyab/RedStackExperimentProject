package Header.CustomerIdHeader.dto;

public class CustomerResponse {

    private String customerId;
    private String name;


    public CustomerResponse(String customerId, String name ){

        this.customerId = customerId;
        this.name= name;


    }

    public CustomerResponse setCustomerId(String customerId){
        this.customerId = customerId;
        return this;
    }

    public String getCustomerId(){
        return customerId;
    }

    public String getName(){
        return name;
    }
}
