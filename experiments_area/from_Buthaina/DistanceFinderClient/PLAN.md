# Distance Finder Client – Plan

## 1. Client and Server
- Client: My Java application.
- Server: Google Maps API.

## 2. Request and Response
- Send: Source, destination and driving mode with live traffic.
- Receive: Driving distance in metres.
- Convert metres to kilometres and print the result.

## 3. What I Need
- Google Cloud project – to use Google Maps.
- Routes API – to calculate the route.
- API key – to authorize the request (provided by instructor).
- API URL – server address.
- POST method – to send the request.
- JSON body – source and destination.
- Headers – API key and field mask.
- Unirest – to send HTTP requests.
- Java 17 and Maven – to build the project.

## 4. My Steps
1. Create a Maven project.
2. Add Unirest.
3. Read Google Maps documentation.
4. Get the API key from the instructor.
5. Send the request using Unirest.
6. Read the response.
7. Convert metres to kilometres.
8. Print the distance.

## Expected Output
`Distance from Muscat to Sohar: <210-230> km`