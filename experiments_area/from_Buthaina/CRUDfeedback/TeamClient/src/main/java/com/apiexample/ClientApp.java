package com.apiexample;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONObject;
import kong.unirest.json.JSONArray;
public class ClientApp {

    public static void main(String[] args) {

        String url = "http://localhost:8080/feedback";

        try {
            // CREATE - POST
            HttpResponse<JsonNode> post1 =
                    Unirest.post(url)
                            .header("Content-Type", "application/json")
                            .body("{\"name\":\"Buthaina\",\"message\":\"Great service\"}")
                            .asJson();

            JSONObject created1 = post1.getBody().getObject();
            int firstId = created1.getInt("id");

            System.out.println("Created: " + created1);

            // CREATE another feedback
            HttpResponse<JsonNode> post2 =
                    Unirest.post(url)
                            .header("Content-Type", "application/json")
                            .body("{\"name\":\"Sara\",\"message\":\"Very good experience\"}")
                            .asJson();

            JSONObject created2 = post2.getBody().getObject();
            int secondId = created2.getInt("id");

            System.out.println("Created: " + created2);

            // READ - GET
            HttpResponse<JsonNode> get1 = Unirest.get(url).asJson();
            JSONArray feedbackList = get1.getBody().getArray();

            System.out.println("All feedback: " + feedbackList);

            // UPDATE - PUT
            HttpResponse<JsonNode> put =
                    Unirest.put(url + "/" + firstId)
                            .header("Content-Type", "application/json")
                            .body("{\"message\":\"Great service, thank you!\"}")
                            .asJson();

            System.out.println("Updated: " + put.getBody());

            // DELETE
            HttpResponse<JsonNode> delete =
                    Unirest.delete(url + "/" + secondId).asJson();

            System.out.println("Deleted: " + delete.getBody());

            // READ again
            HttpResponse<JsonNode> get2 = Unirest.get(url).asJson();

            System.out.println("Remaining feedback: " + get2.getBody());

        } catch (Exception e) {
            System.out.println("Something went wrong:");
            System.out.println(e.getMessage());
        } finally {
            Unirest.shutDown();
        }
    }
}