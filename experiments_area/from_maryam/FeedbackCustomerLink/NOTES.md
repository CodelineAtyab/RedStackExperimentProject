PART 1: Reading assignment
1.1 Networking:
Q1. What is the difference between a private and a public IP address? Give an example range of each (for example 192.168.x.x)?

Private IP Address:
A Private IP Address is used for communication within a local network (LAN). 
It enables devices such as computers, smartphones, and printers to exchange data internally.
Example: 192.168.1.10

Public IP Address: 
A Public IP Address is an IP address used to communicate outside a local network over the internet.
Example: 203.0.113.10

Source: https://www.geeksforgeeks.org/computer-networks/difference-between-private-and-public-ip-addresses/

Q2. What is the difference between a static and a dynamic IP address? Which one does your home router usually give your laptop, and why does that matter for a server?
Static IP Address:
is an IP address that does not changed frequently or constantly it is reserved for a specific computer or device.
This type of IP address does not dynamically change with time, but will only change through an action done by the user or the network administrator.

Dynamic IP Address:
IP address which is changed from time to time. In contrast to the static IP, an IPv6 address is obtained by DHCP server – (Dynamic Host Configuration Protocol) automatically.

Source: https://www.geeksforgeeks.org/computer-networks/difference-between-private-and-public-ip-addresses/
A static IP address stays the same, while a dynamic IP address can change.

My home router usually gives my laptop a dynamic private IP address using DHCP.
This is important for a server because the IP address can change when I restart the router or reconnect to Wi-Fi. If it changes, the old link may not work.



Q3. What does a DHCP server do, and what does a DHCP client do? Which one is your laptop and which one is your router?

DHCP Server:A DHCP server automatically gives IP addresses to devices on a network. It avoids IP address conflicts,
reduces manual work, and makes it easier to manage network connections.

Source:https://www.ruijie.com/en-global/support/faq/what-does-a-dhcp-server-do

DHCP client: requests an IP address from the DHCP server.

In my home network, the router usually acts as the DHCP server, and my laptop acts as the DHCP client.

Q4.When your Spring Boot server is set to listen on each of these, who can reach it?

127.0.0.1 >>> 	Only applications on my own laptop.

localhost >>>  	Only applications on my own laptop.

My private IP >>> 	My laptop and other devices on the same network, if the firewall allows it, sometime not allow so we must turn off the firewall

0.0.0.0 >>>   The server listens on all network interfaces. My laptop and other devices on the same network can reach it, if the firewall allows it.

Source:http://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/net/InetAddress.html?utm


Q5. Why can a colleague not open http://localhost:8081 from their own laptop and see your server?
Because localhost always refers to the same device. My partner laptop will connect to itself, not my laptop. 
They must use my private IP address to access my server.


Q6. Why does a dynamic private IP make "give your colleague the link" unreliable after a restart?
Because my laptop may get a new IP address after restarting or reconnecting to Wi-Fi. This means the old link may not work anymore.

.......................................................................................................................................................................

1.2 SDLC (Software Development Life Cycle): 

What is Requirement Gathering and Planning?
Requirement gathering>>> means understanding what the user needs from the software.(gathering information from the user)
Planning means deciding how to do the work, how much time is needed, and what resources are required.

Q2. What is an SRS (Software Requirements Specification)? What does it contain and who writes it?
 as the name suggests, is a complete specification and description of requirements of the software that need to be fulfilled for the successful development of the software system.
These requirements can be functional as well as non-functional depending upon the type of requirement. 
The interaction between different customers and contractors is done because it is necessary to fully understand the needs of customers
Source: https://www.geeksforgeeks.org/software-engineering/software-requirement-specification-srs-format/


Q3. What is an SDS (Software Design Specification), and how is it different from an SRS?
document that describes how software will be built to satisfy its requirements. IEEE 1016 defines it as a representation of a software system used 
to communicate design information. Where a requirements document captures what the software must do, the design specification captures how the team 
plans to implement it, from architecture and module structure through data models, interfaces, and the rationale behind each design decision.

Software Design Specification vs. Software Requirements Specification: 

The software requirements specification (SRS) and the software design specification are distinct, sequential documents. An SRS defines functional, 
performance, interface, and safety requirements, while the design specification translates those requirements into an implementable architecture with
module designs, algorithms, data structures, and interface definitions.

Source: https://www.jamasoftware.com/requirements-management-guide/writing-requirements/software-design-specification/

Q4. What is an SLA (Service Level Agreement)? Give one example.
define the response and resolution times your team commits to, helping set clear expectations and measure performance.
Source:https://www.atlassian.com/itsm/service-request-management/slas
An SLA is an agreement between a service provider and a customer about the expected service quality.
Example: The system should be available 99.9% of the time.

Q5. What happens in each SDLC phase?

Design: Plan how the software will look and work.

Develop: Write the code and build the software.

Test: Check the software and find errors.

Deploy: Make the software available for users.

Maintain: Fix problems and improve the software after release.

Q6. In which SDLC phase is the work you do in this issue? Where did requirement gathering happen for it?
My work is mainly in the development and testing phases because I wrote the code and tested the API using Postman.
Requirement gathering happened in the task description, where the requirements and expected results were explained.
......................................................................................................................................................
1.3 Agile, Scrum and Kanban (revision)

Q1. What is Agile in one or two sentences?
Agile is an approach to software development that emphasizes iterative development, incremental delivery, customer
collaboration, continuous feedback, and responding to changing requirements
Source: https://www.geeksforgeeks.org/computer-networks/difference-between-private-and-public-ip-addresses/
another word Agile is a way of developing software in small steps. It allows teams to get feedback and make changes during the project

Q2. What are the main Scrum parts?

Sprint: a short period of time when the team works on specific tasks.

Backlog: a list of tasks and features that need to be done.

Daily stand-up: a short daily meeting to share progress and problems.

Review: a meeting to show the completed work.

Retrospective: a meeting to discuss what went well and what can be improved.

Q3. What is Kanban?
Kanban is a way to manage work using a board with columns such as To Do, In Progress, and Done.
It also limits how many tasks can be in progress at the same time

Q4. What are three differences between Scrum and Kanban?

Scrum
Work is divided into sprints.
Has fixed roles and meetings.
Usually plans work for each sprint.

Kanban
Work moves continuously.
Does not require fixed roles or meetings.
Does not require fixed roles or meetings.

Source: https://www.atlassian.com/agile/kanban/kanban-vs-scrum

....................................................................................................................................................................
1.4 Active Directory, IAM and LDAP

Q1. What is IAM and what two questions does it answer?
IAM (Identity and Access Management) manages user identities and access to systems. It answers two questions: Who are you? And what are you allowed to do?

Q2. What is LDAP?
Lightweight Directory Access Protocol (LDAP) is an Internet Protocol that runs over TCP/IP and is used to access directory information.
LDAP is commonly used to access Active Directory.
Source: https://www.geeksforgeeks.org/computer-networks/difference-between-private-and-public-ip-addresses/

Q3. What is Active Directory?
is a directory service that manages and organizes network resources, such as users, computers, and security policies, within a Windows environment
Source:https://www.manageengine.com/products/ad-manager/what-is-active-directory-and-how-does-it-work.html

Q4. How do they relate?
IAM is the general idea of managing users and their access. Active Directory is a Microsoft service that stores user information. LDAP is one way applications
can communicate with a directory like Active Directory to find and check users
....................................................................................................................................................................................................
PART 2: Spring Boot change

Step A: Server Address Testing
127.0.0.1 >> Worked 
localhost >>Worked
Private IP >> Worked
0.0.0.0 >>  Worked with localhost and Private IP 

Final configuration:
properties
server.port=8081
server.address=0.0.0.0
chose 0.0.0.0 because it allows the server to listen on all network interfaces.

Test from another device
I could not test the connection from another device because I was working alone and did not have another device available on the same Wi-Fi network.
The application was successfully tested on my laptop using 0.0.0.0, localhost, and my private IP.


.........................................................................................................
Step B: Postman Testing

POST >> /customers >>  200 OK – Customer created

POST >> /feedback >> 200 OK – Feedback created with customerId

GET >> /feedback/f1 >> 200 OK – Returned feedback with customerId

GET >> /feedback >> 200 OK – Returned all feedback with customerId

POST >> /feedback with an unknown customerId >> 404 Not Found – Customer not found

Unknown customerId decision:
I chose 404 Not Found because the customer ID does not exist in the customer list.

