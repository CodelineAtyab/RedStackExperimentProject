Round 1: My Client → Partner's Server

My partner started their Spring Boot server.

My partner shared their IP address and port.

I updated the server address in my client.

I ran my Java client.

Result: The client connected successfully and received the JSON response.

The output displayed the name and favourites correctly.

Round 2: Partner's Client → My Server

I started my Spring Boot server.

I shared my IP address and port with my partner.

My partner updated their client configuration.

My partner ran their Java client.

Result: The client connected successfully and received my JSON response.

The output displayed the name and favourites correctly.

Changing Server Data

We changed the name and data in the server JSON.

We ran the client again.

The client displayed the updated values successfully.

Blockers :
The main blocker was the Windows Firewall. My partner's client could not connect to my server because the firewall was blocking the connection.

To solve this issue, I had to turn off the Windows Firewall temporarily during testing.

After turning it off, my partner was able to connect to my server successfully.

What Was Harder Than Expected?

Allowing communication between two computers was harder than expected, especially understanding how the firewall affects the client-server connection.