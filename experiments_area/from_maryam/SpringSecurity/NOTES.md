Part 2: Spring Security Default Behavior

 What is a Cookie?
A cookie is a small piece of data stored by the browser. The server creates it, the browser stores it, and sends it back to the server with later requests.

What is a Session?
A session stores information about a user's login on the server. The browser stores a session ID in a cookie called JSESSIONID.


How does Session-Based Authentication work?

The user enters their username and password.
The server verifies the information of login.
The server creates a session.
The browser receives a JSESSIONID cookie.
The browser sends this cookie with later requests.
The server uses the session ID to recognize the logged-in user.


 Cookie and Session Test Results

Cookie name: JSESSIONID.
After login, the browser stored the session cookie.
The /feedbacks endpoint returned [] after successful login.
After deleting JSESSIONID, the browser required authentication again.
After accessing /feedbacks again, a new JSESSIONID cookie appeared.
 
Postman Test Results

GET >> /feedbacks >> No credentials >> 401 Unauthorized 
GET >> /feedbacks >> Basic Auth (user) >> 200 OK 
POST /feedbacks >>   Basic Auth (user) >> 401 Unauthorized 













