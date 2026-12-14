
package com.DistanceFinderClient;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;

public class DistanceFinderClient {

    public static void main(String[] args) {

        String source = "Muscat";
        String destination = "Sohar";

        String apiKey = System.getenv("GOOGLE_MAPS_API_KEY");

        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("Google Maps API key is missing.");
            return;
        }

        try {
            String requestBody = """
                    {
                      "origin": {
                        "address": "%s"
                      },
                      "destination": {
                        "address": "%s"
                      },
                      "travelMode": "DRIVE",
                      "routingPreference": "TRAFFIC_AWARE"
                    }
                    """.formatted(source, destination);

            HttpResponse<JsonNode> response = Unirest.post(
                            "https://routes.googleapis.com/directions/v2:computeRoutes")
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "routes.distanceMeters")
                    .body(requestBody)
                    .asJson();

            if (response.getStatus() == 200) {

                JsonNode responseBody = response.getBody();

                if (responseBody == null ||
                        !responseBody.getObject().has("routes") ||
                        responseBody.getObject().getJSONArray("routes").length() == 0) {

                    System.out.println("No route found.");
                    return;
                }

                int distanceMeters = responseBody.getObject()
                        .getJSONArray("routes")
                        .getJSONObject(0)
                        .getInt("distanceMeters");

                double distanceKm = distanceMeters / 1000.0;

                System.out.printf(
                        "Distance from %s to %s: %.1f km%n",
                        source, destination, distanceKm);

            } else {
                System.out.println("Google Maps error: "
                        + response.getStatus());
            }

        } catch (Exception e) {
            System.out.println("Request failed: " + e.getMessage());
        }
    }
}
