# Issue #710 – Customer ID from Request Header

## 1. What I changed
- Customer ID is now received from the `X-Customer-Id` HTTP header.
- The JSON body contains only `comment` and `type`.
- The response still includes the customer ID.
- Added checks for missing header, comment, type, and invalid customer ID.

## 2. Postman Headers
The three automatic headers are:
- `X-Customer-Id`
- `Content-Type`
- `Accept`

## 3. What is @RequestHeader?
`@RequestHeader` reads information from an HTTP request header.

I used it to get the customer ID from `X-Customer-Id`.

## 4. Postman Tests

| Test | Expected Status | Result |
|---|---|---|
| Add feedback | 201 | Passed |
| Get all feedback | 200 | Passed |
| Missing customer header | 400 | Passed |
| Invalid customer ID | 400 | Passed |
| Missing comment | 400 | Passed |
| Missing type | 400 | Passed |
| Lowercase header | 201 | Passed |
| Conflicting customer IDs | 201 | Passed |
| Get feedback by ID | 200 | Passed |
| Update feedback | 200 | Passed |
| Delete feedback | 202 | Passed |

## 5. Extra Tests
- Lowercase header works because HTTP header names are case-insensitive.
- When the header and body have different customer IDs, the API uses the header ID.

## 6. Missing Required Header
Spring normally returns `400 Bad Request` when a required header is missing.

I used `required = false` so I could return my own message:
`X-Customer-Id header is required`.

## 7. Blockers
No blockers.
