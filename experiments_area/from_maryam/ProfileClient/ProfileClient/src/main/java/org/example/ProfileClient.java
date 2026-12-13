
package org.example;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;

public class ProfileClient {

    private static final String BASE_URL =
            "http://localhost:8081/feedback";

    public static void main(String[] args) {

        // POST: Create first feedback
        HttpResponse<JsonNode> postResponse1 =
                Unirest.post(BASE_URL)
                        .header("Content-Type", "application/json")
                        .body("{\"name\":\"Maryam\",\"message\":\"Great service\"}")
                        .asJson();

        System.out.println("Created:");
        System.out.println(postResponse1.getBody());

        // POST: Create second feedback
        HttpResponse<JsonNode> postResponse2 =
                Unirest.post(BASE_URL)
                        .header("Content-Type", "application/json")
                        .body("{\"name\":\"Sara\",\"message\":\"Good experience\"}")
                        .asJson();

        System.out.println("Created:");
        System.out.println(postResponse2.getBody());

        // GET: Read all feedback
        HttpResponse<JsonNode> getResponse =
                Unirest.get(BASE_URL)
                        .asJson();

        System.out.println("All feedback:");
        System.out.println(getResponse.getBody());

        var feedbackArray = getResponse.getBody().getArray();

        System.out.println("Number of feedback: "
                + feedbackArray.length());

        // PUT: Update first feedback
        HttpResponse<JsonNode> putResponse =
                Unirest.put(BASE_URL + "/1")
                        .header("Content-Type", "application/json")
                        .body("{\"message\":\"Excellent service\"}")
                        .asJson();

        System.out.println("Updated:");
        System.out.println(putResponse.getBody());

        // DELETE: Delete second feedback
        HttpResponse<JsonNode> deleteResponse =
                Unirest.delete(BASE_URL + "/2")
                        .asJson();

        System.out.println("Deleted:");
        System.out.println(deleteResponse.getBody());

        // GET: Check remaining feedback
        HttpResponse<JsonNode> finalResponse =
                Unirest.get(BASE_URL)
                        .asJson();

        System.out.println("Remaining feedback:");
        System.out.println(finalResponse.getBody());
    }
}
