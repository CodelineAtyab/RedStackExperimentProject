import java.util.HashMap;

public class FeedbackLookup {
    public static void main(String[] args) {

        HashMap<String, String> feedbackByCustomer = new HashMap<>();

        // Store customer IDs and their comments
        feedbackByCustomer.put("cust_1", "Great service");
        feedbackByCustomer.put("cust_2", "Slow delivery");
        feedbackByCustomer.put("cust_3", "Needs dark mode");

        // Retrieve customer comments using their IDs
        System.out.println(feedbackByCustomer.get("cust_2"));
        System.out.println(feedbackByCustomer.get("cust_3"));
        System.out.println(feedbackByCustomer.get("cust_9"));
    }
}