# Plan for DistanceFinderClient

[Issue #503](https://github.com/CodelineAtyab/RedStackExperimentProject/issues/503) asks how far a taxi would drive between two places if it left now. I’ll start with Muscat and Sohar in Oman, then try Ruwi and Seeb.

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
| Body `origin.address` | `Muscat, Oman` | Sets the starting place. |
| Body `destination.address` | `Sohar, Oman` | Sets the destination. |
| Body `travelMode` | `DRIVE` | Requests a route by car. |
| Body `routingPreference` | `TRAFFIC_AWARE` | Takes current traffic into account when selecting the route. |

The origin and destination are separate JSON objects, each with an `address` field. I’ll leave out `departureTime` so Google uses the time of the request. Traffic can change the route Google chooses, but the distance may stay the same.

### What my program expects back

I’ll check the HTTP status and inspect the JSON response. If Google returns a route, I’ll read `routes[0].distanceMeters` and divide by `1000.0`. For example, 12,345 metres would become 12.345 km. This is a conversion example, not a measured distance between the two cities.

The final output must follow this format exactly.

```text
Distance from <source> to <destination>: <number> km
```

If the request fails, I’ll print a short explanation with the HTTP status when available. If the response has no routes or no distance, I’ll report that no distance was found. I’ll check for those cases before reading the first route.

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
| Unirest for Java | I’ll add `com.konghq:unirest-java-core` to the Java 17 Maven project to send the request and read the response. | [Unirest installation](https://kong.github.io/unirest-java/installation/) |
| JSON support | I’ll use `com.konghq:unirest-modules-gson` with Unirest 4 to handle JSON. The core library does not bundle a parser. | [Unirest JSON modules](https://kong.github.io/unirest-java/installation/) and [response handling](https://kong.github.io/unirest-java/responses/) |

## 4. Implementation steps

1. Keep the entire project in `experiments_area/from_Alaa/DistanceFinderClient/`. Check that its own `pom.xml` targets Java 17 and run `mvn clean test-compile` before adding dependencies.
2. Add Unirest core and its Gson module using the same version through the Unirest Maven BOM. Reload Maven and run `mvn clean test-compile` again.
3. Confirm the Google Cloud setup, then read `GOOGLE_MAPS_API_KEY` with `System.getenv()`. If it is missing or blank, stop before sending the request. Never print or commit the key.
4. Start with Muscat and Sohar. Use Unirest to send the POST request and inspect the status and raw response body during development. Keep request headers out of logs.
5. Check for an HTTP error, a connection problem, invalid JSON, an empty route list or a missing distance. Give a clear message for each failure instead of crashing.
6. Convert the first route’s distance to kilometres. Print only the required distance line on success, using the original place names.
7. Repeat with Ruwi and Seeb. Check the conversion against the returned metres and verify the exact output format. Test missing-key and no-route handling without exposing the key.
8. Record any blocker in `BLOCKERS.md` with the attempted step, exact error or response with secrets removed, and likely cause. If nothing blocked the work, write `No blockers` and describe one part that was harder than expected.
9. Run `mvn clean test-compile` one final time. Review the staged files for secrets and unrelated changes, include both Markdown files, and link the pull request with `Closes #503`.
