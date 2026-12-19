# NOTES - #930 Sign in with Google and Urgent Gmail Alerts

Project: EmpAPI (Spring Boot 3.3.5, Maven, Spring Security, Oracle Free DB)
Author: Mohammed Alsiyabi
Builds on: #761, #799 (HTTP Basic and roles) and #800 (Swagger at /docs)

## What I added

| Part | What | Where |
|---|---|---|
| 1 | Sign in with Google (`.oauth2Login`) next to the existing HTTP Basic login | `SecurityConfig`, `application.properties` |
| 1 | `GET /me` returns the signed-in Google user's name and email | `MeController`, `MeResponse` |
| 2 | `gmail.readonly` scope and `GET /gmail/urgent` (10 newest INBOX emails) | `GmailController`, `GmailService`, `GmailMessage`, `EmailCheckResponse` |
| 2 | Regex check of the subject and snippet | `UrgencyService` |
| 2 | One Slack alert per urgent email, sent with Unirest | `SlackService` |

New dependencies:

- `spring-boot-starter-oauth2-client` (version from the Spring Boot 3.3.5 parent). In the session the starter was written as `spring-boot-starter-security-oauth2-client`, which is its new name in Spring Boot 4. My project is on Spring Boot 3, where the name is `spring-boot-starter-oauth2-client`.
- `com.konghq:unirest-java-core` 4.10.1. Unirest 4 core has no JSON parser, so I read Gmail's answer with `asString()` and parse it with Jackson's `ObjectMapper`, which Spring Boot already includes.

## Running it

The three secrets are read from environment variables, or from a local `.env` file in the `EmpAPI` folder that is never committed (`.gitignore` already covers `.env`). `application.properties` loads it with `spring.config.import=optional:file:.env[.properties]`. `.env.example` shows the variable names without values.

```
GOOGLE_CLIENT_ID=...
GOOGLE_CLIENT_SECRET=...
SLACK_WEBHOOK_URL=...
```

In Google Cloud Console the OAuth client is a "Web application" with this authorized redirect URI:
`http://localhost:8080/login/oauth2/code/google`

## A. OAuth 2.0

### The four roles

| Role | In this task |
|---|---|
| **Resource Owner** | Me, the person who owns the Google account and the Gmail inbox. |
| **Client** | My Spring Boot app (EmpAPI). It wants to use my data, but it must ask me first. |
| **Authorization Server** | Google's login and consent service (`accounts.google.com`). It checks who I am, asks for my consent and issues the tokens. |
| **Resource Server** | The Gmail API (`gmail.googleapis.com`). It holds my emails and only answers requests that carry a valid access token. |

### The authorization code flow in my own words

1. I open `http://localhost:8080/me` and I am not logged in.
2. My app does not ask for my Google password. It redirects my browser (302) to Google with its client ID, the scopes it wants, the redirect URI and a random `state` value. It also saves `state` in my session.
3. I log in on Google's own page and Google asks if I agree to share the listed data.
4. Google redirects my browser back to `/login/oauth2/code/google` with a short-lived **code** and the same `state`.
5. My app checks that `state` matches the saved one, so nobody can inject a login I did not start.
6. My app then calls Google directly, server to server, and swaps the code for tokens. It sends the **client secret** with this call, which proves it really is my app.
7. Google returns an **ID token** (who I am) and an **access token** (what the app may do). Spring checks the ID token's signature, saves me and the tokens in my session, and sends me back to `/me`.
8. For `/gmail/urgent`, my app sends the access token to the Gmail API as `Authorization: Bearer <token>`. Gmail checks the token with Google and returns only what the scope allows.

The browser only carries the code. The tokens travel between Google and my server, which is why the client secret never has to leave the server.

### Diagram

```
 Browser (me)               EmpAPI (Spring Boot)           Google (auth server)        Gmail API
     |  1. GET /me                  |                              |                        |
     |----------------------------->|                              |                        |
     |  2. 302 to Google            |                              |                        |
     |   (client_id, scope, state)  |                              |                        |
     |<-----------------------------|                              |                        |
     |  3. log in + consent         |                              |                        |
     |------------------------------------------------------------>|                        |
     |  4. 302 back with code+state |                              |                        |
     |<------------------------------------------------------------|                        |
     |  GET /login/oauth2/code/google?code=..&state=..             |                        |
     |----------------------------->|  5. check state              |                        |
     |                              |  6. code + client secret     |                        |
     |                              |----------------------------->|                        |
     |                              |  7. ID token + access token  |                        |
     |                              |<-----------------------------|                        |
     |  302 to /me, then JSON       |                              |                        |
     |<-----------------------------|                              |                        |
     |  GET /gmail/urgent           |  8. Bearer access token      |                        |
     |----------------------------->|------------------------------------------------------>|
     |                              |  emails (read only)          |                        |
     |  JSON list of 10 emails      |<------------------------------------------------------|
     |<-----------------------------|  one Slack POST per urgent email -> Slack webhook     |
```

## B. Tokens

| Token | What it is | Who reads it | In my app |
|---|---|---|---|
| **ID Token** | A signed JWT about **who the user is** (name, email, issuer, expiry). It comes from OpenID Connect, which adds login on top of OAuth. | The client (my app) | Spring checks it and builds the `OidcUser`. `/me` reads name and email from it. |
| **Access Token** | A key that lets the client **call an API** for the user, only within the granted scopes. It expires after about an hour. | The resource server (Gmail) | Sent as `Bearer` to the Gmail API in `GmailService`. |
| **Refresh Token** | A long-lived token used to get a new access token without asking the user again. Google only sends one when the app asks for offline access. | The authorization server | Not used. My app does not ask for offline access, so when the access token expires I just sign in again. |

## C. Scopes and permissions

- A **scope** is one named permission that the app asks for, for example `email` or `https://www.googleapis.com/auth/gmail.readonly`. Google shows the scopes on the consent screen, and the access token only works for the scopes I approved.
- My scopes: `openid` (log in with OpenID Connect and get an ID token), `profile` (my name), `email` (my email address) and, for Part 2, `gmail.readonly`.
- **Why `gmail.readonly` is sensitive:** it lets an app read every email and all their metadata. Google puts it in its **restricted** group, the strictest kind of sensitive scope. A public app that uses it needs Google's verification and a security assessment. My app stays in "Testing" mode, so only the test users I add can use it, and Google warns that the app is not verified.
- **Least privilege** means asking only for the access the task needs. I need to read emails, not send, delete or label them, so I use `gmail.readonly`, not `gmail.modify` or `https://mail.google.com/`. My code also only sends GET requests to Gmail.
- **No Google password needed:** I type my password on Google's page, never in my app. My app only gets tokens that are limited by scope and time, and that I can revoke at any time in my Google account. This solves the "PROBLEM" slide from the session, where giving an app my email and password gave it full access.
- **Why sign in again for Gmail:** the access token from the first login was issued only for `openid profile email`. Adding a scope to `application.properties` does not change a token I already have. Spring keeps that token in my session, so I have to log out (or use a new private window) and sign in again. Google then shows a new consent screen for the extra Gmail permission and issues a new token that includes it.

## D. Authentication vs authorization

- **Authentication** = proving who I am.
  - HTTP Basic: Spring checks `username:password` against the in-memory users.
  - Google Sign-In (OpenID Connect): Google checks my login, and my app trusts the signed ID token. `/me` shows the result.
- **Authorization** = what I am allowed to do.
  - My app: `anyRequest().authenticated()` and the `@PreAuthorize` role rules. A Google user has no ADMIN or CUSTOMER role, so they get 403 on `/customers` and `/feedback`.
  - Google OAuth: the scopes I consent to decide what the access token may do. `gmail.readonly` authorizes my app to read, not to change, my emails.
  - Gmail API: it checks that the access token is valid and has the right scope before answering.

## E. Security

- **Client secret stays on the server:** it proves to Google that a token request really comes from my app. If it were in the browser, a JavaScript file or Git, anyone could pretend to be my app.
- **Slack webhook URL stays private:** the URL is the only key. Anyone who has it can post messages to my channel. It is never logged by `SlackService`.
- **Environment variables:** the secrets live outside the code, so they never get into Git and each developer or server can use its own values. `application.properties` only holds `${...}` placeholders. The local `.env` file is ignored by Git, and I never paste tokens into Slack or screenshots.

## F. Regex

Final regex (the team's default, unchanged):

```java
(?i)\b(urgent|asap|immediately|action required|deadline today)\b
```

- `(?i)` makes it ignore case, so `URGENT`, `Urgent` and `urgent` all match.
- `\b` is a word boundary: the match must start and end where a word starts or ends.
- `( | | )` means any one of these words or phrases.
- `UrgencyService` compiles it once with `Pattern.compile`, then uses `Matcher.find()`, which looks for the pattern anywhere in the text. `matcher.group()` returns the exact text that matched (for example `ASAP`), and `matched` is `null` when nothing matches.
- The subject is checked first, then the snippet.

| Text | Result | Matched |
|---|---|---|
| Please reply ASAP | Urgent | `ASAP` |
| URGENT: invoice | Urgent | `URGENT` |
| This is not urgently needed | Not urgent | `null` |
| Lunch on Thursday? | Not urgent | `null` |

These are unit tests in `UrgencyServiceTest`.

**Why whole-word matching matters:** without `\b`, the pattern would find `urgent` inside `urgently`, so "This is not urgently needed" would trigger a false Slack alert. It would also match inside longer words. False alerts make people ignore the alerts that matter.

## G. Screenshots

My email address is blurred in every screenshot. No token, client secret or webhook URL is visible.

### 1. Successful Google Sign-In (`GET /me`)

![Google Sign-In](screenshots/930-1-signin.png)

### 2. Gmail consent screen with the extra permission

After I added `gmail.readonly`, Google asked only for the new permission ("View your email messages and settings") and showed that EmpAPI already had some access from Part 1.

![Gmail consent screen](screenshots/930-2-gmail-consent.png)

### 3. Slack alerts

One alert for each urgent email: `Server check` (ASAP in the snippet) and `URGENT: invoice` (in the subject). `Lunch on Thursday?` did not send an alert.

![Slack alerts](screenshots/930-3-slack-alert.png)

### 4. Account that is not a test user is blocked

![Access blocked](screenshots/930-4-not-test-user.png)

## Test results

| Test | Result |
|---|---|
| `mvn clean test` | 29 tests passed (20 existing, 7 regex, 2 Slack message format) |
| `GET /me` after Google Sign-In | Returned my name and email from the Google ID token |
| Basic Auth `maintainer` on `/feedback` | 200 |
| `/feedback` without credentials | 401 with `WWW-Authenticate: Basic`, same as #799 |
| `GET /gmail/urgent` before the test emails | 10 emails checked, none urgent, 0 Slack alerts |
| `GET /gmail/urgent` after sending 3 test emails | `URGENT: invoice` urgent (`URGENT`), `Server check` urgent (`ASAP` from the snippet), `Lunch on Thursday?` not urgent (`null`), 2 Slack alerts |

## H. Challenges

No blockers.

Harder than expected: proving that an account that is not a test user gets blocked. In Part 1 my second Google account signed in without any problem, even though the app was in Testing mode with only my own account as a test user. Google's documentation explains that apps asking only for the basic identity scopes (`openid`, `email`, `profile`) are open to every Google user. The test-user list only blocks other accounts once the app asks for more, so the block appeared after I added `gmail.readonly` in Part 2.

Other problems I solved:

- `SessionCreationPolicy.STATELESS` from #799 does not work with Google login, because Spring keeps the `state` value and the tokens in the session. I changed it to `IF_REQUIRED`. Basic Auth still works because it checks the credentials on every request.
- The starter name from the session (`spring-boot-starter-security-oauth2-client`) is the Spring Boot 4 name. My project is on Spring Boot 3.3.5, where it is `spring-boot-starter-oauth2-client`.
- `authorization_request_not_found`: a Google login started in one incognito session and finished in another. Chrome shares one session between all open incognito windows, so I closed all of them and started one clean login.
- Getting the client secret and the webhook URL into `.env` without showing them: Google no longer shows an old client secret, so I created a new one. I read the values into `.env` from PowerShell so they never appeared in the terminal or in a file that Git tracks.
- Unirest 4 core cannot parse JSON on its own, so I read Gmail's answer as text and parse it with Jackson, which Spring Boot already includes.

## Sources

- OAuth 2.0 roles and the authorization code flow (RFC 6749): https://datatracker.ietf.org/doc/html/rfc6749
- Google: Using OAuth 2.0 for web server applications: https://developers.google.com/identity/protocols/oauth2/web-server
- Google: OpenID Connect: https://developers.google.com/identity/openid-connect/openid-connect
- Google: OAuth app audience and testing rules (basic scopes exception): https://developers.google.com/identity/protocols/oauth2/production-readiness/overview
- Gmail API scopes (gmail.readonly is restricted): https://developers.google.com/workspace/gmail/api/auth/scopes
- Google: Restricted scope verification: https://developers.google.com/identity/protocols/oauth2/production-readiness/restricted-scope-verification
- Gmail API `users.messages.list`: https://developers.google.com/workspace/gmail/api/reference/rest/v1/users.messages/list
- Gmail API `users.messages.get`: https://developers.google.com/workspace/gmail/api/reference/rest/v1/users.messages/get
- Spring Security OAuth 2.0 Login: https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html
- Spring Boot externalized configuration (config import, environment variables): https://docs.spring.io/spring-boot/reference/features/external-config.html
- Slack: Sending messages using incoming webhooks: https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/
- Unirest 4 installation (JSON modules): https://kong.github.io/unirest-java/installation
- Java `Pattern`: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/regex/Pattern.html
