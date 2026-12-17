# Plan for DistanceFinderClient

[Issue #503](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/503) asks how far a taxi would drive between two places if it left now. I’ll start with a drive from Sohar to Muscat in Oman, then try Ruwi and Seeb.

## 1. Client and server roles

- **Client.** My PC is the host running my Java 17 Maven application, which uses Unirest to send an HTTPS request.
- **Server.** Google hosts the Routes API at `routes.googleapis.com`, where it calculates a driving route using current traffic and returns the result.

## 2. Request and response

### What my program sends

I’ll send one HTTP POST request to `https://routes.googleapis.com/directions/v2:computeRoutes`.

| Part | Value | Purpose |
| --- | --- | --- |
| Header `Content-Type` | `application/json` | Tells Google how to read the request body. |
| Header `X-Goog-Api-Key` | Value read from `GOOGLE_MAPS_API_KEY` at runtime | Identifies the Google Cloud project making the request. |
| Header `X-Goog-FieldMask` | `routes.distanceMeters` | Requests only the distance for each returned route. |
| Body `origin.address` | `Sohar, Oman` | Sets the starting place. |
| Body `destination.address` | `Muscat, Oman` | Sets the destination. |
| Body `travelMode` | `DRIVE` | Requests a route by car. |
| Body `routingPreference` | `TRAFFIC_AWARE` | Takes current traffic into account when selecting the route. |

The origin and destination are separate JSON objects, each with an `address` field. I’ll leave out `departureTime` so Google uses the time of the request. Traffic can change the route Google chooses, but the distance may stay the same.

### What my program expects back

I’ll use `asJson()` to receive an `HttpResponse<JsonNode>`. After checking the HTTP status, I’ll read the response as a `JSONObject` and get the `routes` array. I’ll read `distanceMeters` from the first route and divide by `1000.0` to keep fractional kilometres. For example, 12,345 metres converts to 12.345 km.

The final output must follow this format exactly.

```text
Distance from <source> to <destination>: <number> km
```

If Google returns an HTTP error, I’ll print the status code. If `routes` is missing or empty, I’ll print `No route found.` before trying to read the first entry. If the request or JSON parsing throws an exception, I’ll print `Unable to retrieve the distance.`

## 3. Everything needed to make the request

| Item | What I need and why | Where to check |
| --- | --- | --- |
| Google Cloud project and billing | I’ll confirm that billing is active on the project associated with my key. Traffic-aware routing can cost more. | [Routes API setup](https://developers.google.com/maps/documentation/routes/cloud-setup) and [traffic options](https://developers.google.com/maps/documentation/routes/config_trade_offs) |
| Routes API | I’ll enable the Routes API in that same project so it can call Compute Routes. | [Enable the Routes API](https://developers.google.com/maps/documentation/routes/cloud-setup) |
| API key | I’ve saved the key in the Windows user variable `GOOGLE_MAPS_API_KEY`. I’ll check that its restrictions allow the Routes API and send it only in the key header. | [Google credentials and key setup](https://developers.google.com/maps/documentation/routes/get-api-key) |
| HTTPS endpoint and method | I’ll use the Compute Routes POST endpoint above with an internet connection. | [Compute Routes reference](https://developers.google.com/maps/documentation/routes/reference/rest/v2/TopLevel/computeRoutes) |
| Content type and field mask | I’ll identify the body as JSON and specify the required response field mask so the API returns distance in metres. | [Get a route](https://developers.google.com/maps/documentation/routes/compute_route_directions) |
| Origin and destination | I’ll supply place names as address strings and include Oman to reduce ambiguity. | [Specify locations](https://developers.google.com/maps/documentation/routes/specify_location) |
| Driving and traffic settings | I’ll use `DRIVE` and `TRAFFIC_AWARE` for a trip starting now. | [Set the level of traffic data](https://developers.google.com/maps/documentation/routes/config_trade_offs) |
| Unirest for Java | I’ll add `com.konghq:unirest-java:3.14.5` to send the POST request from Java 17. | [Trainer’s Maven setup](https://github.com/CodelineAtyab/RedStackExperimentProject/blob/4d030d3a403332f69404ad20670fe0c684dc9a45/experiments_area/from_atyab/ClientAppExampleProject/pom.xml) |
| JSON support | I’ll use Unirest’s `JSONObject` and `JSONArray` to read the first route and its distance. | [Trainer’s Java example](https://github.com/CodelineAtyab/RedStackExperimentProject/blob/4d030d3a403332f69404ad20670fe0c684dc9a45/experiments_area/from_atyab/ClientAppExampleProject/src/main/java/org/example/Main.java) |

## 4. Implementation steps

1. Keep the entire project in `experiments_area/from_Alaa/DistanceFinderClient/`. Check that its own `pom.xml` targets Java 17 and run `mvn clean test-compile` before adding dependencies.
2. Add `unirest-java` version `3.14.5` to `pom.xml`, reload Maven and run `mvn clean test-compile` again.
3. Confirm the Google Cloud setup, then read `GOOGLE_MAPS_API_KEY` with `System.getenv()`. If it is missing or blank, stop before sending the request. Never print or commit the key.
4. Build the JSON body as a Java `String` using `+` to insert the source and destination. Include `DRIVE` and `TRAFFIC_AWARE`, set the three headers above and send the body using `Unirest.post(url)` and `asJson()`.
5. Check `response.isSuccess()`. If the request succeeded, check that `routes` exists and contains at least one entry before calling `getJSONObject(0)`.
6. Read `getInt("distanceMeters")` from the first route, divide by `1000.0` and print the distance using the format above.
7. Repeat with Ruwi and Seeb. Check the conversion against the returned metres and verify the exact output format. Test missing-key and no-route handling without exposing the key.
8. Record any blocker in `BLOCKERS.md` with the attempted step, exact error or response with secrets removed, and likely cause. If nothing blocked the work, write `No blockers` and describe one part that was harder than expected.
9. Run `mvn clean test-compile` one final time. Review the staged files for secrets and unrelated changes, include both Markdown files, and link the pull request with `Closes #503`.
