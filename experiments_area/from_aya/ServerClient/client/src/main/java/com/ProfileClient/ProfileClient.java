package com.ProfileClient;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.UnirestException;
import kong.unirest.json.JSONObject;
import kong.unirest.json.JSONArray;

public class ProfileClient {

    private static final String SERVER_URL = "http://192.168.100.134:8080/profile";

    public static void main(String[] args) {

        try {
            HttpResponse<JsonNode> response = Unirest.get(SERVER_URL)
                    .queryString("name", "Maryam")
                    .asJson();

            JSONObject body = response.getBody().getObject();

            System.out.println("Name: " + body.getString("name"));

            JSONArray favourites = body.getJSONArray("favourites");

            for (int i = 0; i < favourites.length(); i++) {

                JSONObject favourite = favourites.getJSONObject(i);

                System.out.println(favourite.getInt("id") + " - " + favourite.getString("title"));
            }

        } catch (UnirestException e) {
            System.out.println("Could not connect to server.");
        }
    }
}
