package Header.CustomerIdHeader.dto;


public class CustomerRequest {

    private String name;

    public CustomerRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // The server generates the customer ID.
}

