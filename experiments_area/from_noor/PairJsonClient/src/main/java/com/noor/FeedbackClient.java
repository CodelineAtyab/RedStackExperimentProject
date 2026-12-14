package com.noor;

import kong.unirest.Unirest;
import kong.unirest.HttpResponse;
import kong.unirest.json.JSONObject;
import kong.unirest.json.JSONArray;

public class FeedbackClient {

    public static void main(String[] args) {

        String url = "http://localhost:8081/feedback";

        // POST
        HttpResponse<String> postResponse = Unirest.post(url)
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Noor\",\"message\":\"Good service\"}")
                .asString();

        JSONObject feedback = new JSONObject(postResponse.getBody());

        System.out.println("POST: " + feedback);

        int id = feedback.getInt("id");

        // GET
        HttpResponse<String> getResponse = Unirest.get(url)
                .asString();

        JSONArray feedbackList = new JSONArray(getResponse.getBody());

        System.out.println("GET: " + feedbackList);

        // PUT
        HttpResponse<String> putResponse = Unirest.put(url + "/" + id)
                .header("Content-Type", "application/json")
                .body("{\"message\":\"Excellent service\"}")
                .asString();

        JSONObject updatedFeedback = new JSONObject(putResponse.getBody());

        System.out.println("PUT: " + updatedFeedback);

        // DELETE
        HttpResponse<String> deleteResponse = Unirest.delete(url + "/" + id)
                .asString();

        JSONObject deletedFeedback = new JSONObject(deleteResponse.getBody());

        System.out.println("DELETE: " + deletedFeedback);
    }
}