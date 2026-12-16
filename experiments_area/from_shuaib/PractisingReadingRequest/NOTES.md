# NOTES.md: Enum refactor and Spring Security (#761)

Project: `PractisingReadingRequest` (package `com.example.PractisingReadingRequest`)
Builds on: #682 (DTOs), #708 (service tests), #709 (status codes), #710 (header)

---

## Work done before this issue

### #682: Request and response DTOs
- Added a `dto` package: `CustomerRequest`, `CustomerResponse`, `FeedbackRequest`, `FeedbackResponse`.
- DTOs are plain classes with no logic. Request DTOs hold only what the client may send. Response DTOs hold only what the client may see.
- Response DTOs have a chained `setMessage(...)` that returns `this`.
- Controllers convert by hand: request DTO -> model, model -> response DTO.
- One thing the client can no longer send: `id`. The server generates it.


### #709: ResponseEntity and status codes everywhere
- Every controller method returns `ResponseEntity`.
- Rules: 200 get/update, 201 create, 202 delete, 400 bad body, 404 unknown id in the URL.
- Services return `null` or `false` for unknown ids, so the controller decides and there are no 500 errors.
- Added the `FeedbackType` enum (PRAISE, COMPLAIN, SUGGESTION) here.


### #710: Customer id in a header
- `POST /feedbacks` reads the customer id from the `X-Customer-Id` header with `@RequestHeader(value = "X-Customer-Id", required = false)`. Comment and type come from the body.
- `FeedbackRequest` has only `comment` and `type`. The response still has `belongsToId`.
- With `required = false` my own code answers when the header is missing, so I can return my own message.

- Source: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestheader.html

---

## #761 Part 1: Enum refactor

- `FeedbackType` enum has PRAISE, COMPLAIN, SUGGESTION.
- Request DTO, model, response DTO and services all use `FeedbackType`. No `String` type is left, and no type is compared as text.

- A bad type (`"banana"`) returns 400. Spring already returned 400 on its own. I added `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) so the 400 has a clear message listing the valid types.
- I put the handler in its own `exception` package because it is not a controller and applies to all controllers. #709 and #710 said `@ControllerAdvice` was not needed, but this issue needs a clear 400 for a bad enum value.
- The handler catches every unreadable body (including broken JSON), so the message says "If you send a type, it must be one of ...".


## #761 Part 2: Default Spring Security behaviour

Added only `spring-boot-starter-security`, no config.

- Console: Spring printed `Using generated security password: ...` for user `user`.


## #761 Part 3: HTTP Basic with two roles

- `config/SecurityConfig` with two in-memory users:
  - `admin` / `admin123` -> ADMIN
  - `customer` / `customer123` -> CUSTOMER
  - Passwords use `{noop}` (plain text, practice only).
- Rules:
  - GET and POST `/feedbacks`: ADMIN and CUSTOMER
  - DELETE `/feedbacks` and `/feedbacks/{id}`: ADMIN only
  - Everything else: any logged-in user
- No or wrong credentials -> 401. CUSTOMER on an ADMIN-only endpoint -> 403.
- I disabled CSRF because the API is used from Postman, and that fixed the "every POST is 403" problem from Part 2.
- `.roles("ADMIN")` stores `ROLE_ADMIN`, and `hasRole("ADMIN")` adds the prefix, so they match.
- Only `httpBasic` is configured, so there is no login page and no session cookie flow.
- Source (Spring Security docs): https://docs.spring.io/spring-security/reference/index.html

### Postman results (Authorization -> Basic Auth)

| Request | Auth | Result |
|---|---|---|
| GET /feedbacks | none | **EDIT** (401) |
| GET /feedbacks | admin / wrong | **EDIT** (401) |
| GET /feedbacks | customer | **EDIT** (200) |
| POST /customers | admin | **EDIT** (201) |
| POST /feedbacks | customer | **EDIT** (201) |
| POST /feedbacks, type banana | admin | **EDIT** (400) |
| DELETE /feedbacks/f1 | customer | **EDIT** (403) |
| DELETE /feedbacks/f1 | admin | **EDIT** (202) |
| DELETE /feedbacks/f1 | none | **EDIT** (401) |

Decoded Basic header: the part after `Basic ` is Base64 of `admin:admin123`, so it is encoded, not encrypted: **EDIT** (what you saw).


## Blockers
- No Blockers

---

# #930: Sign in with Google and urgent Gmail alerts

Branch: `feature/930-shuaib-google-oauth-gmail-alerts`

## What changed

| File | Change |
|---|---|
| `pom.xml` | `spring-boot-starter-security-oauth2-client`, `com.konghq:unirest-java-core` |
| `application.properties` | Google registration with `${GOOGLE_CLIENT_ID}` / `${GOOGLE_CLIENT_SECRET}`, scopes, `slack.webhook-url=${SLACK_WEBHOOK_URL:}`, optional import of a local `.env` |
| `config/SecurityConfig` | added `.oauth2Login(...)`, kept `.httpBasic(...)`, session policy `STATELESS` -> `IF_REQUIRED` |
| `controller/MeController` | `GET /me` -> `{name, email}` from the signed-in Google user |
| `controller/GmailController` | `GET /gmail/urgent` |
| `service/GmailService` | two Gmail API GET calls with Unirest + `Authorization: Bearer <token>` (read only) |
| `service/UrgencyChecker` | the urgency regex |
| `service/SlackService` | `POST` to my Incoming Webhook with Unirest |
| `exception/GmailApiException` + handler | Gmail errors (403 etc.) come back with a clear message instead of a 500 |
| `.gitignore`, `.env.example` | `.env` is never committed |

## How to run

1. Copy `.env.example` to `.env` (or set the same three variables in the IntelliJ run configuration) and fill in `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `SLACK_WEBHOOK_URL`.
2. Start the app, open `http://localhost:8080/me` in a private window.
3. Then open `http://localhost:8080/gmail/urgent`.
4. `http://localhost:8080/logout` signs out (needed after adding a scope).

## Why the session policy changed

`STATELESS` means Spring never stores anything in a session. OAuth login has three browser trips (my app -> Google -> back to `/login/oauth2/code/google`). Between them Spring must remember the `state` value it sent to Google and, after login, *who* the user is. With no session, every request looks anonymous again, so the app keeps sending the browser to Google: a redirect loop. `IF_REQUIRED` creates a session only when it is needed (OAuth login). HTTP Basic still sends credentials on every request and does not need one, so Postman from #799 still works.

## Flow diagram (authorization code flow, in my own words)

```
 Me (resource owner)       Browser            My Spring Boot app (client)      Google login (authorization server)     Gmail API (resource server)
        |                     |                          |                                   |                                   |
        | open /me ---------->|------ GET /me ---------->|                                   |                                   |
        |                     |<-- 302 to Google --------|  (not signed in yet)              |                                   |
        |                     |------------------- login + consent screen ------------------>|                                   |
        | type password, agree (only Google sees my password)                                |                                   |
        |                     |<-- 302 /login/oauth2/code/google?code=abc&state=xyz ---------|                                   |
        |                     |------ code ------------->|                                   |                                   |
        |                     |                          |-- code + client secret (server to server) -->|                        |
        |                     |                          |<-- access token + ID token ------------------|                        |
        |                     |<-- 302 back to /me ------|  (user now in the session)        |                                   |
        |                     |------ GET /gmail/urgent ->|                                  |                                   |
        |                     |                          |-- Authorization: Bearer <access token> ------------------------------->|
        |                     |                          |<-- messages (read only) -----------------------------------------------|
```

## Reading

**Four roles.** Resource owner = me, the Google user who owns the mailbox. Client = my Spring Boot app. Authorization server = Google's login and consent screen (`accounts.google.com`), which issues tokens. Resource server = the Gmail API, which holds my emails and checks the token.

**Access token vs ID token vs refresh token.**
- *Access token*: a key for the resource server. It says "this app may do X (the scopes) for this user until it expires". My app sends it to Gmail as `Bearer`. It is not meant to be read by the app.
- *ID token* (OpenID Connect): a signed JWT *for the client*. It says *who* signed in (`sub`, `name`, `email`). This is the "sign in" part. Spring builds the `OidcUser` from it, which is what `/me` reads.
- *Refresh token*: a long-lived token the client can use to get a new access token without asking the user again. Not used in this ticket (access token lasts about 1 hour, then I sign in again).

**Scopes and least privilege (sensitive vs restricted).** A scope limits what the token may do. `openid profile email` only proves who I am. `gmail.readonly` lets the app read every email I have, which can include private data, password reset links, bank mails, so Google classifies it as *restricted*, its strictest level, above *sensitive*. I saw it under "Your restricted scopes" in the Data Access page. Users get a stronger warning, and a public app would need Google verification plus a yearly security assessment. In Testing mode with test users neither is needed. Least privilege = ask for the smallest access that does the job: I asked for `readonly`, not `gmail.modify` or the full `mail.google.com` scope, because the app never sends, deletes or changes mail.

**Authentication vs authorization.** Part 1 (Sign in with Google, OIDC, ID token, `/me`) is *authentication*: who are you? Part 2 (the `gmail.readonly` scope and the access token sent to Gmail) is *authorization*: what may this app do with your account? Spring's `authorizeHttpRequests` rules (which of my endpoints need login) are also authorization, on my own side.

**Why the client secret stays on the server and out of Git.** The secret proves to Google that a code exchange really comes from *my* app. Anyone who has my client ID + secret can pretend to be my app, swap stolen codes for tokens and show my app's name on a consent screen. The browser never needs it (the swap is server to server), and anything committed to Git stays in the history forever, even after deleting it. So it lives only in environment variables / a git-ignored `.env`. If it ever leaks: reset it in Google Cloud Console.

Sources:
- RFC 6749, The OAuth 2.0 Authorization Framework: https://datatracker.ietf.org/doc/html/rfc6749
- Google, Using OAuth 2.0 for Web Server Applications: https://developers.google.com/identity/protocols/oauth2/web-server
- Google, OpenID Connect: https://developers.google.com/identity/openid-connect/openid-connect
- Gmail API scopes: https://developers.google.com/workspace/gmail/api/auth/scopes
- Spring Security OAuth 2.0 Login: https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html
- Slack, Sending messages using incoming webhooks: https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/
- Unirest for Java: https://kong.github.io/unirest-java/

## Final regex

```
(?i)\b(urgent|asap|immediately|action required|deadline today)\b
```

I kept the team default. `(?i)` makes it case-insensitive (`URGENT`, `asap`), `\b` on both sides means whole words only, so `urgently` does not match. The checked text is `Subject + " " + snippet`. `matched` is `matcher.group()`, so it shows the text as written in the email (`ASAP`, `ACTION REQUIRED`).

| Text | Urgent? | matched |
|---|---|---|
| `Please reply ASAP` | yes | `ASAP` |
| `URGENT: invoice` | yes | `URGENT` |
| `This is not urgently needed` | no | null |
| `Lunch on Thursday?` | no | null |

These are also in `src/test/.../service/UrgencyCheckerTest.java`.

## Screenshots (`Output/930/`)

- [ ] `google-sign-in.png`: redirected to Google sign-in from `/me`
- [ ] `me-response.png`: `/me` showing my name and email
- [ ] `blocked-non-test-user.png`: a Google account that is not a test user is blocked
- [ ] `consent-gmail.png`: consent screen asking for the extra Gmail permission
- [ ] `gmail-urgent-response.png`: JSON from `/gmail/urgent`
- [ ] `slack-alert.png`: the alert in my `#alerts-shuaib` channel

## Blockers

- **EDIT**: exact error text, or `No blockers` + one thing that was harder than expected.
