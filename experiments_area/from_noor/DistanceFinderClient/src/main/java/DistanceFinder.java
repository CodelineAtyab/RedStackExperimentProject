import kong.unirest.Unirest;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;

public class DistanceFinder {

    public static void main(String[] args) {

        // Google Routes API endpoint
        String url = "https://routes.googleapis.com/directions/v2:computeRoutes";

        // API Key
        String apiKey = System.getenv("GOOGLE_API_KEY");

        // Locations
        String origin = "Muscat, Oman";
        String destination = "Sohar, Oman";

        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("API key is missing");
            return;
        }

        // JSON request body
        String body = """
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
        """.formatted(origin, destination);

        try {

            // Send POST request
            HttpResponse<JsonNode> response = Unirest.post(url)
                    .header("Content-Type", "application/json")
                    .header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", "routes.distanceMeters")
                    .body(body)
                    .asJson();

            // Step 5: Read response
            if (response.getStatus() == 200) {

                if (!response.getBody().getObject().has("routes") ||
                        response.getBody().getObject().getJSONArray("routes").length() == 0) {

                    System.out.println("No route found");
                    return;
                }

                int distanceMeters = response.getBody()
                        .getObject()
                        .getJSONArray("routes")
                        .getJSONObject(0)
                        .getInt("distanceMeters");

                double distanceKm = distanceMeters / 1000.0;

                // Display distance
                System.out.println("Distance from " + origin
                        + " to " + destination + ": "
                        + distanceKm + " km");

            } else {
                System.out.println("API error: " + response.getStatus());
            }

        } catch (Exception e) {
            System.out.println("Request failed: " + e.getMessage());
        }
    }
}