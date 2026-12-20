package com.apiexample;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONObject;
import kong.unirest.json.JSONArray;
public class ClientApp {

    public static void main(String[] args) {

        try {

            // Send GET request to the server
            HttpResponse<JsonNode> response =
                    Unirest.get("http://192.168.100.11:8080/profile")
                            .queryString("name", "noor")
                            .asJson();

            // Get the JSON object
            JSONObject object = response.getBody().getObject();

            // Read the name
            String name = object.getString("name");

            System.out.println("Name: " + name);

            // Read the favourites array
            JSONArray favourites = object.getJSONArray("favourites");

            // Loop through the favourites
            for (int i = 0; i < favourites.length(); i++) {

                JSONObject favourite = favourites.getJSONObject(i);

                int id = favourite.getInt("id");
                String title = favourite.getString("title");

                System.out.println(id + " - " + title);
            }

        } catch (Exception e) {

            System.out.println("Could not connect to the server.");
            System.out.println(e.getMessage());

        }
    }
}
