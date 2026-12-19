# #930 – Sign in with Google and Urgent Gmail Alerts

Project: `experiments_area/from_Omar/desk-api/Server_Side`
Branch: `feature/930-om4rk1ng-google-oauth-gmail-alerts`

## 1. OAuth 2.0 authorization code flow (in my own words)

### The four roles

| Role | In this project |
|---|---|
| **Resource owner** | Me, the Gmail user who owns the emails |
| **Client** | My Spring Boot app (desk-api on `localhost:8080`) |
| **Authorization server** | Google's login and consent screen (`accounts.google.com`) |
| **Resource server** | The Gmail API (`gmail.googleapis.com`) that holds my emails |

### The flow

```
 Me (browser)            My Spring Boot app             Google login/consent          Gmail API
     |                          |                               |                         |
 1.  |-- GET /gmail/urgent ---->|                               |                         |
 2.  |<-- 302 redirect to Google (client_id, scopes, state) ----|                         |
 3.  |---------------- I log in and click "Continue" --------->|                         |
 4.  |<-- 302 to /login/oauth2/code/google?code=XYZ ------------|                         |
 5.  |-- GET /login/oauth2/code/google?code=XYZ -->|            |                         |
 6.  |                          |-- code + client secret ------>|                         |
 7.  |                          |<-- access token + ID token ---|                         |
 8.  |                          |-- GET messages, Authorization: Bearer <token> --------->|
 9.  |                          |<-- emails (JSON) ---------------------------------------|
10.  |<-- JSON list + Slack alert for each urgent email         |                         |
```

1. I open a protected page in my app.
2. I'm not logged in, so the app sends my browser to Google with its client ID and the scopes it wants.
3. I log in **on Google's page** and agree on the consent screen. My password goes only to Google, never to my app.
4. Google sends my browser back to the redirect URI with a short-lived **code**.
5–7. My app sends the code plus its **client secret** to Google, server to server, and gets back an **access token** and an **ID token**.
8–9. My app calls the Gmail API with `Authorization: Bearer <access token>`.
10. My app checks the emails and sends Slack alerts.

The app needs a **session** (`SessionCreationPolicy.IF_REQUIRED` instead of `STATELESS`) to remember me and the `state` value between steps 2 and 5.

## 2. Reading answers

### Access token vs ID token vs refresh token

| Token | What it is for |
|---|---|
| **Access token** | A key that lets the app call an API (here, Gmail) **for** the user. It's sent as `Authorization: Bearer ...`, and it only allows what the scopes say. It's short-lived (about 1 hour). |
| **ID token** | From OpenID Connect. A signed JWT that says **who** the user is (name, email, Google ID). It's meant for the app, not for calling APIs. |
| **Refresh token** | Lets the app get a new access token when the old one expires, without the user logging in again. Not used in this ticket. |

### Scopes and least privilege

- A **scope** says **what** a token is allowed to do. `openid profile email` only tells the app who I am.
- `gmail.readonly` is **sensitive** because it lets the app read all my emails, which may contain private messages, codes and personal data. That's why Google shows a stronger warning and limits unverified apps to test users.
- **Least privilege** means asking only for the access you really need. My app only needs to *read* emails, so I used `gmail.readonly`, not a scope that can send or delete. The code also only uses `GET` requests on Gmail.

### Authentication vs authorization in this ticket

- **Authentication** (who are you?): Part 1, "Sign in with Google". OpenID Connect gives the app my identity, and `/me` shows my name and email.
- **Authorization** (what may you do?): Part 2. The access token with the `gmail.readonly` scope lets the app read my Gmail. The `SecurityFilterChain` rules (`hasRole`, `authenticated()`) are also authorization.

### Why the client secret must stay on the server and out of Git

The client secret proves to Google that the request really comes from **my** app. Anyone who has it could pretend to be my app and swap codes for tokens. If it's in Git, everyone who can see the repo (and its history, even after deleting the file) has it. So it lives only in environment variables (`GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `SLACK_WEBHOOK_URL`), set in my IntelliJ run configuration, and `.env` is in `.gitignore`.

### Sources

- RFC 6749 – The OAuth 2.0 Authorization Framework: https://datatracker.ietf.org/doc/html/rfc6749
- OpenID Connect Core 1.0: https://openid.net/specs/openid-connect-core-1_0.html
- Google – Using OAuth 2.0 for Web Server Applications: https://developers.google.com/identity/protocols/oauth2/web-server
- Google – Gmail API scopes: https://developers.google.com/workspace/gmail/api/auth/scopes
- Spring Security – OAuth2 Login: https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html
- Slack – Sending messages using incoming webhooks: https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/

## 3. Urgency regex

Final pattern (team default, no changes):

```
(?i)\b(urgent|asap|immediately|action required|deadline today)\b
```

- `(?i)` makes it case-insensitive, so `URGENT`, `Urgent` and `urgent` all match.
- `\b` means whole words only, so `urgently` does **not** match.
- It is checked on **Subject + snippet**.

I kept the team default because it gave the right result for all test cases.

| Text | Urgent? | Result |
|---|---|---|
| `Please reply ASAP` | yes | ✅ matched `ASAP` |
| `URGENT: invoice` | yes | ✅ matched `URGENT` |
| `This is not urgently needed` | no | ✅ no match (`\b` stops `urgent` inside `urgently`) |
| `Lunch on Thursday?` | no | ✅ no match |

## 4. Screenshots

### Part 1 – Google sign-in
![Google sign-in](screenshots/google-signin.png)

### Part 1 – `/me` result
![/me result](screenshots/me-result.png)

### Part 2 – Consent screen with Gmail permission
![Consent screen with Gmail](screenshots/consent-gmail.png)

### Part 2 – `/gmail/urgent` result
![gmail urgent JSON](screenshots/urgent-json.png)

### Part 2 – Slack alert
![Slack alert](screenshots/slack-alert.png)

### Blocked non-test user
![Blocked non-test user](screenshots/blocked-user.png)

## 5. Findings

**Finding 1 – A non-test account was let in because it was linked to my account.**
Only `om9763@gmail.com` is a test user. My second account (`omarking9315@gmail.com`) could still sign in, which surprised me at first. It turned out this account is linked to my main account, so Google let it through. When I tried a completely separate account that is not linked and not a test user (`meowymeowy5@gmail.com`), Google blocked it with "Access blocked". This shows the Testing-mode restriction works: only test users (and accounts connected to them) can use the app.

**Finding 2 – Test email went to Spam.**
My `URGENT: test alert` email landed in **Spam**, so `/gmail/urgent` did not see it, because it only reads INBOX. After marking it "Not spam" it appeared and the Slack alert was sent.

**Finding 3 – Cancel gives `access_denied`.**
Clicking **Cancel** on Google's sign-in screen sends you back to the app's `/login?error` page with `[access_denied]`. That is the user refusing, not the test-user block.

## 6. Blockers

No blockers.

**Harder than expected:** testing the blocked non-test user. My first "non-test" account was let in because it was linked to my main account, which I had not noticed. I only got the "Access blocked" screen after using a completely separate account. Finding the test email in Spam also took some time.