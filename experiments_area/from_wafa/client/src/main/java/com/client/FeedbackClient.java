package com.client;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class FeedbackClient {

    public static void main(String[] args) {

        String url = "http://localhost:8080/feedback";

        // POST
        String feedback = "{\"name\":\"Wafa\",\"message\":\"Good application\"}";

        HttpResponse<JsonNode> postResponse = Unirest.post(url)
                .header("Content-Type", "application/json")
                  .body(feedback).asJson();
        System.out.println("POST: " + postResponse.getStatus());

        JSONObject createdFeedback = postResponse.getBody().getObject();
        System.out.println(createdFeedback);

        int id = createdFeedback.getInt("id");

        // GET

        HttpResponse<JsonNode> getResponse = Unirest.get(url).asJson();

        System.out.println("GET: " + getResponse.getStatus());
        JSONArray feedbackList = getResponse.getBody().getArray();

        for (int i = 0; i < feedbackList.length(); i++) {
            JSONObject num = feedbackList.getJSONObject(i);
            System.out.println(num);
        }

        // PUT
        String updatedMessage = "{\"message\":\"Excellent application\"}";

        HttpResponse<JsonNode> putResponse = Unirest.put(url + "/" + id)
                 .header("Content-Type", "application/json")
                .body(updatedMessage).asJson();
        System.out.println("PUT: " + putResponse.getStatus());
        System.out.println(putResponse.getBody().getObject());

        // DELETE
        HttpResponse<JsonNode> deleteResponse = Unirest.delete(url + "/" + id).asJson();
        System.out.println("DELETE: " + deleteResponse.getStatus());
        System.out.println(deleteResponse.getBody().getObject());

    }
}