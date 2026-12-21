Google OAuth, Gmail and Slack Integration

Google OAuth 2.0 Flow
The authentication flow:
1. The user opens the Spring Boot application.
2. Spring Security redirects the user to Google sign-in.
3. The user signs in with their Google account.
4. Google displays the consent screen and requests the required permissions.
5. After approval, Google redirects the user back to the application.
6. Spring Security manages the authenticated session.
7. The application uses the access token to access Gmail.

Tokens
Access Token: Used to access Google APIs, such as Gmail.
ID Token:Contains information about the authenticated user, such as their identity and email.
Refresh Token:Can be used to obtain a new access token when supported and issued by Google.

OAuth Scopes and Least Privilege
The application uses these scopes:
openid: Identifies the user. 
profile: Provides basic profile information.
email: Provides the user's email address.
https://www.googleapis.com/auth/gmail.readonly: Allows the application to read Gmail messages without modifying or deleting them.

The application follows the principle of least privilege by requesting read-only Gmail access.

Authentication vs Authorization
Authentication: Verifies who the user is. Google OAuth is used for this purpose.
Authorization: Determines what the application is allowed to access. OAuth scopes control the permissions granted to the application.

Client Secret Security
The Google Client ID, Client Secret, and Slack Webhook URL are stored as environment variables.
They are not hardcoded in the Java source code or committed to GitHub.

Environment variables used:
GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET
SLACK_WEBHOOK_URL

Gmail Integration

The endpoint: GET /gmail/urgent

The application:
1. Retrieves the 10 most recent messages from the Gmail INBOX.
2. Fetches the sender, subject, and snippet for each message.
3. Checks the subject and snippet using a regular expression.
4. Returns the checked messages as JSON.
5. Sends a Slack alert for each urgent email.

Gmail messages are only read. The application does not send, delete, or modify emails.

Slack Integration
The application uses Slack Incoming Webhooks and the Unirest HTTP library to send POST requests.
When an urgent email is detected, the application sends a message to the configured Slack channel.

Example alert: Urgent email from maryamalabri56@gmail.com: URGENT: Test email


Blockers and Challenges
Configuring the Google OAuth consent screen and test user.
Adding the Gmail read-only scope and granting permission again.
Configuring environment variables securely.
Connecting Gmail API with the Spring Boot application.
Configuring the Slack Incoming Webhook and testing notifications.


References
Google OAuth 2.0: https://developers.google.com/identity/protocols/oauth2
Gmail API: https://developers.google.com/workspace/gmail/api/guides
Gmail Messages: https://developers.google.com/workspace/gmail/api/reference/rest/v1/users.messages
Slack Incoming Webhooks: https://docs.slack.dev/messaging/sending-messages-using-incoming-webhooks/
