# #710 — Customer ID in a Request Header

PR: [#850](https://github.com/CodelineAtyab/RedStackExperimentProject/pull/850)

## Changes

- I moved `customerId` from the POST feedback body to the `X-Customer-Id` header.
- I kept only `comment` and `type` in `FeedbackRequest`.
- I kept `customerId` in the response.
- I used `@RequestHeader(required = false)` to handle missing or empty headers myself.
- I need to verify the separate `FeedbackUpdateRequest` DTO for PATCH after removing the nested class.

## Run the application

```bash
mvn clean test
mvn spring-boot:run
```

Base URL: `http://localhost:8080`

## Postman Results

### 1. POST /customers — 201 Created

Request:
```json
{"name":"Ahmed"}
```

Response:
```json
{
    "id": "c1",
    "name": "Ahmed",
    "message": "Customer created",
    "messageType": "Success"
}
```

### 2. GET /customers

Response:
```json
[
    {
        "id": "c1",
        "name": "Ahmed",
        "message": "Customer exists",
        "messageType": "Info"
    }
]
```



### 3. POST /feedbacks — 201 Created

Header: `X-Customer-Id: c1`

Request:
```json
{
    "comment": "Excellent service",
    "type": "PRAISE"
}
```

Response:
```json
{
    "id": "f1",
    "customerId": "c1",
    "comment": "Excellent service",
    "type": "PRAISE",
    "message": "Feedback created",
    "messageType": "Success"
}
```

I confirmed that the feedback was linked to `c1` using the header.

## Status

I ran the application and tested the three requests above without blockers. My current Maven test result and the remaining Postman tests are not yet recorded.
