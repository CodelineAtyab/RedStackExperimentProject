Ticket #930: Sign in with Google and Urgent Gmail Alerts
1. What I built
   Part 1: .oauth2Login(...) in the SecurityFilterChain (.httpBasic(...) is still there). GET /me returns the signed-in user's name and email.
   Part 2: the gmail.readonly scope and GET /gmail/urgent. It reads the 10 newest INBOX emails, checks Subject + snippet with a regex, sends one Slack message per urgent email, and returns from, subject, urgent and matched for each.
   The client ID, client secret and Slack webhook URL come only from the environment variables GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET and SLACK_WEBHOOK_URL.
2. OAuth flow in my own words

Roles: the resource owner is me, the client is my Spring Boot app, the authorization server is Google's login and consent screen, and the resource server is the Gmail API.

I open /me, and my app sends my browser to Google.
I log in on Google's page and agree on the consent screen. My password goes only to Google.
Google sends my browser back to my app with a short-lived code.
My app swaps the code plus its client secret for an access token and an ID token.
My app calls the Gmail API with Authorization: Bearer <token>.
3. Reading answers
   Tokens: the access token lets the app call an API within its scopes. The ID token says who the user is. The refresh token gets a new access token when the old one expires (not implemented, as the ticket says).
   Scopes and least privilege: a scope limits what a token can do. gmail.readonly lets the app read private emails, so Google shows a stronger warning. Least privilege means asking only for what the app needs, so I used a read-only scope.
   Authentication vs authorization: signing in and showing my name at /me is authentication ("who are you?"). Letting the app read my Gmail is authorization ("what may you do?").
   Client secret: it proves a request comes from my app. Anyone who has it can pretend to be my app, and a secret committed to Git stays in the history. So it lives only in an environment variable.
4. Final regex
   (?i)\b(urgent|asap|immediately|action required|deadline today)\b

Team default, no words added. (?i) ignores case, and \b matches whole words only, so urgently does not match.

Text	Urgent?
Please reply ASAP	yes
URGENT: invoice	yes
This is not urgently needed	no
Lunch on Thursday?	no
5. Slack alert

I created my own Incoming Webhook from the Slack docs and call it with Unirest (an HTTP POST with a small JSON body). Format: :rotating_light: Urgent email from <From>: <Subject>


7. Blockers
   No Google link on the login page. I was running a different project whose pom.xml had no OAuth starter. I added the starter, properties, environment variables and .oauth2Login(...) to this project.
   Webhook URL in application.properties. I found it before committing. The line now reads slack.webhook.url=${SLACK_WEBHOOK_URL}.
   Endpoint differed from the ticket. It used /gmail/messages, had no matched field and returned urgent as a string. I fixed all three.
8. Sources
   OAuth 2.0 (RFC 6749): https://datatracker.ietf.org/doc/html/rfc6749
   OpenID Connect Core 1.0: https://openid.net/specs/openid-connect-core-1_0.html
   Google OAuth 2.0: https://developers.google.com/identity/protocols/oauth2
   Spring Security OAuth2 login: https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html
   Slack incoming webhooks: https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/
   Unirest for Java: https://kong.github.io/unirest-java/