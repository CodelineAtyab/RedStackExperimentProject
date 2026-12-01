package com.redstack.ProfileServer;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class ProfileClient {

    private static final String SERVER_ADDRESS = "http://localhost:8080";

    public static void main(String[] args) {
        try {
            JSONObject firstRequest = new JSONObject().put("name", "Sara").put("message", "Great service");

            HttpResponse<JsonNode> createdResponse =
                    Unirest.post(SERVER_ADDRESS + "/feedback").header("Content-Type", "application/json").body(firstRequest).asJson();

            JSONObject created = createdResponse.getBody().getObject();
            int feedbackId = created.getInt("id");

            System.out.println("Created: " + created.getInt("id") + " - " + created.getString("name") + " - " + created.getString("message"));

            HttpResponse<JsonNode> listResponse = Unirest.get(SERVER_ADDRESS + "/feedback").asJson();

            JSONArray items = listResponse.getBody().getArray();
            System.out.println("All feedback: " + items.length() + " item(s)");

            JSONObject updateRequest = new JSONObject().put("message", "Great service, thank you");

            HttpResponse<JsonNode> updateResponse =
                    Unirest.put(SERVER_ADDRESS + "/feedback/{id}")
                            .routeParam("id", String.valueOf(feedbackId))
                            .header("Content-Type", "application/json")
                            .body(updateRequest)
                            .asJson();

            JSONObject updated = updateResponse.getBody().getObject();

            System.out.println("Updated: " + updated.getInt("id") + " - " + updated.getString("name") + " - " + updated.getString("message"));

            HttpResponse<String> deleteResponse =
                    Unirest.delete(SERVER_ADDRESS + "/feedback/{id}").routeParam("id", String.valueOf(feedbackId)).asString();

            System.out.println("Deleted feedback " + feedbackId + " (HTTP " + deleteResponse.getStatus() + ")");

            HttpResponse<JsonNode> finalListResponse = Unirest.get(SERVER_ADDRESS + "/feedback").asJson();

            System.out.println( "Feedback remaining: " + finalListResponse.getBody().getArray().length());

        } catch (Exception exception) {
            System.out.println("Feedback API request failed: " + exception.getMessage());
        } finally {
            Unirest.shutDown();
        }
    }
}