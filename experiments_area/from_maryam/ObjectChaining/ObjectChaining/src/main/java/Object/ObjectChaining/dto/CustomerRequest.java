package Object.ObjectChaining.dto;

public class CustomerRequest {

    private String name;


    public CustomerRequest(){

    }
    public  String getName(){
        return name;
    }

    public void setName(){
        this.name = name;
    }
    // her we did not use id because the server is the one that generates the client id not the person sending the request.
}
