package com.unirestGetClient;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;

public class FeedbackClient {

    public static void main(String[] args) {

        String baseUrl = "http://localhost:8080";

        // POST - Create feedback
        String body = "{\"name\":\"Latifa\",\"message\":\"Great service\"}";

        HttpResponse<JsonNode> postResponse = Unirest.post(baseUrl + "/feedback")
                .header("Content-Type", "application/json")
                .body(body)
                .asJson();

        System.out.println("POST Status: " + postResponse.getStatus());
        System.out.println("Created: " + postResponse.getBody());

        // GET - Read all feedback
        HttpResponse<JsonNode> getResponse = Unirest.get(baseUrl + "/feedback")
                .asJson();

        System.out.println("GET Status: " + getResponse.getStatus());
        System.out.println("All feedback: " + getResponse.getBody());

        // Get the generated feedback ID
        int id = postResponse.getBody().getObject().getInt("id");

        // PUT - Update feedback
        String updateBody = "{\"message\":\"Excellent service\"}";

        HttpResponse<JsonNode> putResponse = Unirest.put(baseUrl + "/feedback/" + id)
                .header("Content-Type", "application/json")
                .body(updateBody)
                .asJson();

        System.out.println("PUT Status: " + putResponse.getStatus());
        System.out.println("Updated: " + putResponse.getBody());

        // DELETE - Remove feedback
        HttpResponse<JsonNode> deleteResponse = Unirest.delete(baseUrl + "/feedback/" + id)
                .asJson();

        System.out.println("DELETE Status: " + deleteResponse.getStatus());
        System.out.println("Deleted: " + deleteResponse.getBody());
    }
}