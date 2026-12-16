1. HTTP Basic & RBAC: Four BCrypt-encoded users (admin, maintainer, customer1->C001, customer2->C002); missing/wrong credentials return 401 (authentication), wrong role returns 403 (authorization), Basic header (e.g. YWRtaW46YWRtaW4xMjM= -> admin:admin123) is Base64-encoded not encrypted (needs HTTPS), and browsers cache Basic credentials until closed.
2. Profile & RBAC: RBAC attaches permissions to roles rather than individual users for maintainability; GET /customers/profile takes no ID from the caller, reads authentication.getName() from Spring Security, looks up the customer ID in InMemoryUserStore, and returns 403 for users without ROLE_CUSTOMER or a linked customer ID.
3. Swagger & Public Paths: Added springdoc-openapi-starter-webmvc-ui 3.2.1 with springdoc.swagger-ui.path=/docs and Basic Auth @SecurityScheme; permitted /docs, /docs/**, /swagger-ui/**, /swagger-ui.html, /v3/api-docs, and /v3/api-docs/** via permitAll() before anyRequest().authenticated() (rule order matters top-to-bottom; permitAll opens paths while authenticated requires login, and public docs risk exposing the API surface in production).
4. OpenAPI vs Swagger UI & Spec Path: OpenAPI is the machine-readable JSON API specification (/v3/api-docs, saved as openapi.json) while Swagger UI (/docs) renders it interactively; in openapi.json, path /customers/profile method get returns 200 OK with CustomerResponse schema.
5. Blockers & Sources: No blockers; hardest part was matching springdoc 3.2.1 to Spring Boot 4.1.2 and keeping permitAll rules before anyRequest().authenticated(). Sources: Spring Security Docs (method-security & http basic), Springdoc OpenAPI Docs, MDN HTTP Authentication.


## OAuth 2.0 & Gmail + Slack Integration

### 1. Four OAuth 2.0 Roles & Authorization Code Flow
- **Resource Owner**: The user who owns the Google account and Gmail inbox.
- **Client**: Our Spring Boot `desk_api` application requesting access on the user's behalf.
- **Authorization Server**: Google's OAuth2/OIDC server (login and consent screen) that authenticates the user and issues tokens.
- **Resource Server**: The Gmail API (`https://gmail.googleapis.com`) that holds the user's emails and validates the `Authorization: Bearer <token>` header.

```
User (Resource Owner) ---> [GET /me or /gmail/urgent] ---> Spring Boot App (Client)
User <--- [302 Redirect to Google Consent] <--- Spring Boot App
User ---> [Logs in & Approves Scopes] ---> Google (Authorization Server)
Google ---> [302 Redirect /login/oauth2/code/google?code=...] ---> Spring Boot App
Spring Boot App ---> [POST code + client_id + client_secret] ---> Google (Authorization Server)
Google ---> [Access Token + ID Token] ---> Spring Boot App
Spring Boot App ---> [GET /users/me/messages (Bearer Access Token)] ---> Gmail API (Resource Server)
```

### 2. Access Token vs ID Token vs Refresh Token
- **Access Token**: Short-lived credential sent as `Authorization: Bearer <token>` to resource servers (like Gmail API) to authorize API calls within the granted scopes.
- **ID Token**: OIDC JWT returned during sign-in that proves who the user is (contains claims like `sub`, `name`, `email`).
- **Refresh Token**: Long-lived token used by the client to obtain a new access token without prompting the user to log in again.

### 3. Scopes, Sensitive Scopes & Least Privilege
- `openid profile email` only identifies the user (authentication/profile).
- `https://www.googleapis.com/auth/gmail.readonly` is treated as a **sensitive** scope because it grants access to private email content, so Google displays a stronger consent warning.
- **Least privilege**: Request only the minimum permissions needed (`gmail.readonly` instead of full `mail.google.com` or modify/send scopes), so the app can never send, delete, or modify emails.

### 4. Authentication vs Authorization
- **Authentication**: Part 1 (`openid profile email` + ID token + `GET /me`) — verifying who the user is.
- **Authorization**: Part 2 (`gmail.readonly` scope + access token sent to Gmail API) — granting our app permission to read the user's inbox.

### 5. Why Client Secret Stays on the Server and Out of Git
- The `client_secret` proves the app's identity when exchanging the authorization code for tokens. If committed to Git or exposed in browser/client code, anyone could impersonate the app. Keeping `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, and `SLACK_WEBHOOK_URL` in environment variables keeps secrets out of source control.

### 6. Urgency Regex & Checks
- **Pattern**: `(?i)\b(urgent|asap|immediately|action required|deadline today)\b`
- **Why**: `(?i)` makes matching case-insensitive; `\b...\b` enforces whole-word boundaries so partial matches like `urgently` do not trigger false positives.

| Text | Urgent? |
| --- | --- |
| `Please reply ASAP` | yes |
| `URGENT: invoice` | yes |
| `This is not urgently needed` | no (whole words only) |
| `Lunch on Thursday?` | no |
