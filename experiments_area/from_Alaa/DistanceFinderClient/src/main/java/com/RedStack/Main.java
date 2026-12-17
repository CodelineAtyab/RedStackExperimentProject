package com.RedStack;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class Main {
    public static void main(String[] args) {
        String apiKey = System.getenv("GOOGLE_MAPS_API_KEY"); //stored in the environment variables

        if (apiKey == null || apiKey.isBlank()) { //check API key
            System.err.println("GOOGLE_MAPS_API_KEY is missing.");
            return;
        }

        //destination we want to calculate
        String source = "Sohar";
        String destination = "Muscat";

        String url = "https://routes.googleapis.com/directions/v2:computeRoutes";

        // the body in JSON
        String jsonPayload = "{" + "\"origin\":{\"address\":\"" + source + ", Oman\"}," + "\"destination\":{\"address\":\"" + destination + ", Oman\"}," + "\"travelMode\":\"DRIVE\","
                + "\"routingPreference\":\"TRAFFIC_AWARE\"" + "}";
        try {
            // Send POST request
            HttpResponse<JsonNode> response = Unirest.post(url).header("Content-Type", "application/json").header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "routes.distanceMeters").body(jsonPayload).asJson();

            // Check if the request was successful
            if (!response.isSuccess()) {
                System.out.println("Request failed: " + response.getStatus());
                return;
            }

            JSONObject jsonObject = response.getBody().getObject(); //save and get the respone

            if (!jsonObject.has("routes")) {//Check if the response contains routes
                System.out.println("No route found.");
                return;
            }

            JSONArray routes = jsonObject.getJSONArray("routes"); //get list of availabe routes

            if (routes.length() == 0) { //check if list is empty
                System.out.println("No route found.");
                return;
            }

            JSONObject route = routes.getJSONObject(0); //store the first route

            int distanceMeters = route.getInt("distanceMeters"); //store distance in  meters

            double distanceKm = distanceMeters / 1000.0; //convert to km
            System.out.println("Distance from " + source + " to " + destination + ": " + distanceKm + " km");
        }
        catch (Exception e) {
            System.out.println("Unable to retrieve the distance.");
        }
    }
}