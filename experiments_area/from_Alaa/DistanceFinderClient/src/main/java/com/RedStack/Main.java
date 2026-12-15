package com.RedStack;

import com.google.gson.Gson;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;

public class Main {

    record Route(Integer distanceMeters) {}
    record RouteResponse(Route[] routes) {}

    public static void main(String[] args) {
        String apiKey = System.getenv("GOOGLE_MAPS_API_KEY"); //stored in the environment variables

        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("GOOGLE_MAPS_API_KEY is missing.");
            return;
        }

        String source = "Sohar";
        String destination = "Musca";

        String url = "https://routes.googleapis.com/directions/v2:computeRoutes";

        // the body in JSON
        String jsonPayload = """
                {
                  "origin": {"address": "%s, Oman"},
                  "destination": {"address": "%s, Oman"},
                  "travelMode": "DRIVE",
                  "routingPreference": "TRAFFIC_AWARE"
                }
                """.formatted(source, destination);

        try {
            // Send POST request
            HttpResponse<String> response = Unirest.post(url)
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "routes.distanceMeters")
                    .body(jsonPayload)
                    .asString();

            // Check if the request was successful
            if (!response.isSuccess()) {
                System.out.println("Request failed: " + response.getStatus());
                return;
            }

            // Convert JSON response into a Java object
            RouteResponse result = new Gson().fromJson(response.getBody(), RouteResponse.class);


            // Check if a distance is available
            if (result == null || result.routes() == null || result.routes().length == 0 || result.routes()[0] == null || result.routes()[0].distanceMeters() == null) {
                System.out.println("No route found.");
                return;
            }

            // Convert metres to kilometres
            double distanceKm = result.routes()[0].distanceMeters() / 1000.0;

            // Print the distance
            System.out.println("Distance from " + source + " to " + destination + ": " + distanceKm + " km");

        }  catch (Exception e) {
        System.out.println("Unable to retrieve the distance.");
    }
    }
}