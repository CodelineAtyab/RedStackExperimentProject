## 1. Client and Server

Client: My Java program sends a request to Google Maps API.

Server: Google Maps receives the request and returns the distance.


## 2. Request and Response

Request: My Java program sends two locations to Google Maps to get the driving distance with traffic.

Response: Google Maps returns the distance, and my program prints it in km.


## 3. My Plan

1. First, I will set up my Java project.
2. Then, I will learn how to use Unirest.
3. I will check the Google Maps API documentation.
4. I will try to send a request to Google Maps.
5. Finally, I will get the distance and print it in km.


## 4. What I Need

-Google Cloud: A project with billing and Routes API enabled, plus an API Key.
Source: https://developers.google.com/maps/documentation/routes/get-api-key

HTTP Method: POST, to send the request.

API Endpoint: https://routes.googleapis.com/directions/v2:computeRoutes

Headers: Content-Type (JSON), X-Goog-Api-Key (authentication), and X-Goog-FieldMask (select response fields).

JSON Body: Origin (Muscat), destination (Sohar), travelMode (DRIVE), and routingPreference (TRAFFIC_AWARE).

Response: Read routes.distanceMeters and divide by 1000 to get km.
Source: https://developers.google.com/maps/documentation/routes/compute_route_directions

Java Setup: Java 17, Maven, and Unirest to send HTTP requests.
Source: https://kong.github.io/unirest-java/installation/