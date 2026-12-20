Closes #930

# 🔐 Sign in with Google + Gmail → Slack urgent alerts (OAuth 2.0)

This PR adds Google sign-in (OAuth 2.0 / OpenID Connect) to the existing `desk-api`
Spring Boot app, then uses the signed-in user's token to read their 10 most recent
inbox emails, flag the urgent ones with a regex, and push a Slack alert for each.

**What stayed the same:** HTTP Basic auth (from #799) still works in Postman, Swagger
is still public, the Oracle/JPA feedback API is untouched.

---

## 📍 Endpoints added

| Method | Path | What it does |
|---|---|---|
| `GET` | `/me` | Returns the signed-in Google user's **name** and **email** (read from the authenticated principal). |
| `GET` | `/gmail/urgent` | Reads the 10 newest INBOX messages, regex-checks Subject + snippet, sends one Slack alert per urgent email, returns the JSON list. |

---

## 🗺️ The OAuth 2.0 authorization-code flow (in my own words)

OAuth 2.0 lets me give my app **limited** access to my Google account **without ever
giving the app my Google password**. My app never sees the password — it only ever
receives a *token*, and only for the things I agreed to.

### The four roles (mapped to this project)

| Role | Who it is here |
|---|---|
| **Resource owner** | Me — the human who owns the Gmail account. |
| **Client** | My Spring Boot app (`desk-api`, registered in Google as "Isam930"). |
| **Authorization server** | Google — shows the login + consent screen and issues the tokens (`accounts.google.com`). |
| **Resource server** | The Gmail API — holds the data my token unlocks (`gmail.googleapis.com`). |

### The flow, step by step

```
  Browser (me)            My Spring app            Google (Auth server)     Gmail API (Resource server)
       |                        |                          |                          |
  1.   |  GET /me  ───────────> |                          |                          |
       |                        |                          |                          |
  2.   | <── 302 redirect to Google (client_id, redirect_uri, scope, state, PKCE) ──> |
       |                        |                          |                          |
  3.   |  I log in + approve the consent screen ─────────> |                          |
       |                        |                          |                          |
  4.   | <── 302 back to /login/oauth2/code/google with a short-lived CODE ────────── |
       |                        |                          |                          |
  5.   |                        | CODE + client_secret ──> |                          |
       |                        | <── access token (+ ID token, + maybe refresh) ──── |
       |                        |                          |                          |
  6.   |                        |  Authorization: Bearer <access token> ────────────> |
       |                        | <────────────── my 10 newest inbox messages ─────── |
       |                        |                          |                          |
  7.   | <── /me JSON  OR  /gmail/urgent JSON (+ Slack alerts) ──                      |
```

The important part of **step 5**: the code→token exchange happens **server-to-server**,
and it's where the **client secret** is used. The secret never touches the browser.

In Spring Boot this entire dance is handled by `.oauth2Login(...)` in the
`SecurityFilterChain` plus the Google `client-id` / `client-secret` / `scope` in
`application.properties`. I didn't write the redirect or token-exchange code myself.

---

## 📚 Reading answers (with sources)

### Access token vs ID token vs refresh token
- **Access token** — the credential my app sends to the **resource server** (Gmail) as
  `Authorization: Bearer <token>`. Short-lived, and limited to the granted **scopes**.
  It says *what the app may do*, not who the user is.
- **ID token** — a JWT from **OpenID Connect** that proves *who the user is* (name, email,
  `sub`). It's for **authentication** / sign-in, i.e. my `/me` endpoint — it is **not**
  sent to Gmail.
- **Refresh token** — a long-lived credential used to get a **new access token** when the
  old one expires, without asking the user to log in again. **Not used in this ticket**
  (no offline access, no token storage).
- Sources: OAuth 2.0 — RFC 6749 §1.4–1.5 (<https://datatracker.ietf.org/doc/html/rfc6749>);
  OpenID Connect Core §2 (<https://openid.net/specs/openid-connect-core-1_0.html>);
  Google Identity docs (<https://developers.google.com/identity/protocols/oauth2>).

### Scopes — why `gmail.readonly` is "sensitive", and least privilege
- A **scope** is a string that says *what* a token is allowed to do.
  `openid profile email` only reveal **who** the user is — low risk.
- `https://www.googleapis.com/auth/gmail.readonly` grants access to the **contents of the
  user's private email**, which is high privacy impact — so Google classifies it as a
  **sensitive scope**, shows a stronger warning, and requires app verification before it
  can be used in production (I stay in **Testing** mode, so only test users can use it).
- **Least privilege** = ask for the *minimum* access the task needs. I use `gmail.readonly`
  (read only) rather than full `gmail` or `gmail.modify`, because the app only ever reads —
  it never sends, deletes, or changes mail.
- Sources: Google OAuth scopes (<https://developers.google.com/identity/protocols/oauth2/scopes#gmail>);
  Google "sensitive & restricted scopes" (<https://support.google.com/cloud/answer/9110914>).

### Authentication vs authorization — which part is which?
- **Authentication (authn)** = *proving who you are.* In this ticket that's **Part 1**:
  signing in with Google (OIDC ID token) and `/me` reading my identity.
- **Authorization (authz)** = *what you're allowed to do / granting an app access.* That's
  **Part 2**: consenting to the `gmail.readonly` scope so the access token may read my inbox.
- Short version: Part 1 answers *"who are you?"*, Part 2 answers *"what may this app do with
  your data?"*.

### Why the client secret must stay on the server and out of Git
- The client secret is how Google knows the token request is really coming from **my app**.
  Anyone who has it can **impersonate my app**, exchange authorization codes for tokens, and
  burn my app's quota/identity.
- The authorization-code flow deliberately does the code→token swap **server-side** so the
  secret never reaches the browser (where anyone could read it).
- Committing it to Git would expose it to everyone with repo access **and** bake it into the
  history forever. So it lives in a **gitignored `.env` file** / environment variable, and
  `application.properties` only references it by name: `${GOOGLE_CLIENT_SECRET}`.
- Source: Google "Keep your client secret confidential"
  (<https://developers.google.com/identity/protocols/oauth2/web-server>).

---

## 🚨 Urgency regex

**Final pattern:**

```
(?i)\b(urgent|asap|immediately|action required|deadline today)\b
```

In Java:

```java
Pattern.compile("(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");
```

**Why this pattern:**
- `(?i)` — case-insensitive, so `URGENT`, `urgent` and `Urgent` all match.
- `\b ... \b` — **word boundaries** = whole words only. This is the key part: it stops
  `urgent` from matching inside `urgently` (so "this is not urgently needed" is correctly
  **not** urgent).
- It's checked against **Subject + " " + snippet** together, and `matched` reports the exact
  text that triggered it (`Matcher.group()`).
- I kept the team-default word list as-is (no extra words added).

**Required regex checks** — the pattern gives exactly these results:

| Text | Expected | Actual |
|---|---|---|
| `Please reply ASAP` | yes | ✅ matches `ASAP` |
| `URGENT: invoice` | yes | ✅ matches `URGENT` |
| `This is not urgently needed` | **no** (whole words only) | ✅ no match |
| `Lunch on Thursday?` | no | ✅ no match |

**Live evidence from `/gmail/urgent`:**
- `Subject: "URGENT"` → `"urgent": true, "matched": "URGENT"` → Slack alert sent.
- `Subject: "Urgart Test"` → `"urgent": false` (a near-miss that correctly does **not** match).

---

## 📨 Slack alert

- I created my **own** Slack **Incoming Webhook** (following the Slack docs:
  <https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/>), pointed at a
  channel only I'm in.
- The webhook URL lives in the `SLACK_WEBHOOK_URL` env var (loaded from `.env`), **never** in code.
- The alert is sent from Java with **Unirest** (`com.konghq:unirest-java-core`) as an HTTP `POST`
  of a small JSON body. Message format (team default):

  ```
  :rotating_light: Urgent email from <From>: <Subject>
  ```

- **One Slack message per urgent email.** A `200` with body `ok` from Slack = accepted.

---

## 🔒 Read-only guarantee & secrets

- The app **only reads** Gmail — every call is a `GET` to `users/me/messages`. It never sends,
  deletes, or modifies email (the scope is `gmail.readonly`, which can't anyway).
- **No secrets in Git:** `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` and `SLACK_WEBHOOK_URL` all
  come from a gitignored `.env` file; `application.properties` holds only `${PLACEHOLDER}`
  references. `.env.example` (committed) documents the required keys with no real values.

### How to run
```powershell
# .env in the project root holds the real values; application.properties loads it via
# spring.config.import=optional:file:./.env[.properties]
mvn spring-boot:run
```
Then open `http://localhost:8080/me` in a fresh private window and sign in with the Google
test-user account.

---

## 🖼️ Screenshots

> Save the four images under `screenshot/` with these names (or edit the links).

1. **Google sign-in page**
   ![Google sign-in](screenshot/01-google-signin.png)

2. **Consent screen showing the extra Gmail permission (Part 2)**
   ![Consent with Gmail scope](screenshot/02-consent-gmail.png)

3. **Slack alert received**
   ![Slack urgent alert](screenshot/03-slack-alert.png)

4. **Blocked non-test-user (`access_denied`)**
   ![Blocked non-test user](screenshot/04-blocked-non-test-user.png)

---

## 🧱 Blockers (and things that were harder than expected)

Real issues I hit and how I solved them — kept here because they're the kind of thing that
costs an hour if you don't know them:

1. **`invalid_client` / "The OAuth client was not found."**
   Cause: I pasted the real client ID **inside** the `${}` placeholder in
   `application.properties`, so Spring sent Google the literal text `${...the id...}`.
   Fix: keep only `${GOOGLE_CLIENT_ID}` in the file, and put the **raw** value (no braces)
   in `.env`. The braces mean "look this name up" — they belong only in the properties file.

2. **Google Cloud Console wouldn't save the scope.**
   Error: *"An error occurred when updating your scopes data"* (tracking `c5610863275448860`).
   Fix: retry Save (it's flaky), and Brave's Shields were interfering — turning Shields down
   for `console.cloud.google.com` let it save.

3. **`Error 403: access_denied` on the Gmail (sensitive) scope.**
   Even though Part 1 worked, adding `gmail.readonly` hard-blocked me with
   *"has not completed the Google verification process… only developer-approved testers."*
   Cause: a **sensitive** scope strictly requires the account to be on the **Test users** list
   — and being the project owner does **not** count. Fix: add my own account under
   OAuth consent screen → Test users, then re-consent in a fresh window.

4. **Redirect loop / session (the thing that was hardest to reason about).**
   My #799 config used `SessionCreationPolicy.STATELESS`. OAuth login needs a **session** to
   remember me across the redirect to Google and back, so STATELESS caused a loop. Changing it
   to `IF_REQUIRED` fixed it. This was the least obvious part — Basic auth is stateless, but
   OAuth login is not.

5. **Re-consent needed after adding a scope.** A token only carries the scopes it was granted
   *at login time*, so after adding `gmail.readonly` I had to sign in again (fresh private
   window) to get a token that could actually read Gmail; otherwise Gmail returns 403.
