# Task 550 - Customers and Feedback CRUD API

## Project

I continued working on my Employees CRUD project from task 549. I added Customer and Feedback classes and controllers.

I used ArrayList to store the data.

## My Decisions

- If the ID is not found, I return 404 with an error message.
- If the customerId does not exist, the feedback will not be added or updated.
- When I delete a customer, I also delete the feedback related to that customer.
- If a required ID is missing when adding data, I return 400.

## Code

I reused my previous Employees CRUD project and followed the trainer's Customer API example.

I used the same CRUD logic for customers and feedback. I also received help with the code and debugging.

## Blockers

I faced some problems while working on this task:

- Error 500 when adding feedback.
- Extra curly brackets in the controllers.
- Port 8080 was already in use.

I added null checks and corrected the brackets.

## What was difficult?

The difficult part for me was connecting feedback to customers using customerId and deleting the related feedback when deleting a customer.

## Testing

I tested the main CRUD operations using Postman.

I also tested the Employees API from task 549, and the tested endpoints were still working.

I fixed the errors and restarted the server successfully. There were no remaining blockers at the end of this task.


## Task #682 - Request and Response DTOs

## What I learned

DTO stands for Data Transfer Object.

- Request DTO receives data from the client.
- Response DTO returns data to the client.

## What I did

- Created two Request DTOs and two Response DTOs.
- Updated CustomerController and FeedbackController.
- Used UUID to generate IDs automatically.
- Used object chaining with `return this`.

The client no longer needs to send an ID when creating a customer or feedback.

## Testing
I tested the APIs using Postman. All tests passed with 200, 201 and 404 status codes.
I tested the main CRUD operations using Postman.
Final testing was completed successfully.
## Employees API

The Employees API is available in the same project under the com.redstack.employees package.
## Testing

I tested the APIs using Postman.

| Test | Status |
|---|---|
| Create customer | 201 |
| Create feedback | 201 |
| Create feedback with wrong customerId | 404 |
| Get customer feedback | 200 |
| Update customer | 200 |
| Update feedback | 200 |
| Update feedback with wrong customerId | 404 |
| Delete feedback | 200 |
| Delete customer | 200 |
| Cascade deletion | Passed |
| Get all customers | 200 |
| Get all feedback | 200 |
| Update and delete missing IDs | 404 |

I also tested the 
from task 549, and the tested endpoints are still working.

#blockers:
There are no current coding blockers.
I used ChatGPT to help me understand the networkinga
concepts and organize my notes.
# Server Configuration and Customer Feedback

## Part 1: Reading Assignment

### 1.1 Networking Basics

#### Private IP and Public IP

A private IP is used inside a local network.
An example range is 192.168.0.0 to 192.168.255.255.

A public IP is used for communication over the internet.
An example public range is 8.8.8.0/24.

#### Static IP and Dynamic IP

A static IP stays the same, while a dynamic IP can change.

My home router usually gives my laptop a dynamic IP
using DHCP. If the IP changes, other devices may not
be able to reach my server using the old address.

#### DHCP Client and DHCP Server

A DHCP server automatically assigns IP addresses
to devices.

A DHCP client requests an IP address.
My laptop is the client, and my home router is
usually the DHCP server.

#### Server Address

| Server address | Who can reach the server? |
|---|---|
| 127.0.0.1 | Only my laptop |
| localhost | Only my laptop |
| Private IP | My laptop and reachable devices on the local network |
| 0.0.0.0 | Devices that can reach any of my laptop's IPv4 network interfaces |

#### Why can't my colleague use localhost?

Localhost refers to the device itself.
If my colleague uses localhost, the request goes
to their own laptop, not mine.

#### Why is a dynamic IP unreliable?

A dynamic IP may change after restarting or
reconnecting to the network. The old server link
may stop working.

-------------------------------
### 1.2 SDLC

SDLC stands for Software Development Life Cycle.
It is a process used to develop and maintain software.

#### Requirement Gathering and Planning

Requirement gathering means understanding what the
customer needs.

Planning means deciding the tasks, time and resources
needed to complete the project.

#### SRS

SRS stands for Software Requirements Specification.
It describes what the system should do.
It is usually written by business analysts or
requirements engineers with input from stakeholders.

#### SDS

SDS stands for Software Design Specification.
It describes how the system will be designed and built.

SRS explains what to build, while SDS explains
how to build it.

#### SLA

SLA stands for Service Level Agreement.
It is an agreement about the expected service quality.

For example, a server should be available 99.9%
of the time.

#### SDLC Phases

- Design: Plan the system structure.
- Develop: Write the code.
- Test: Check the application and find errors.
- Deploy: Release the application for use.
- Maintain: Fix bugs and improve the application.

#### My Current Task

I am working mainly in the development and testing
phases.

Requirement gathering happened when the trainer
defined the requirements and acceptance criteria
in the GitHub issue.

### 1.3 Agile, Scrum and Kanban

#### Agile

Agile means developing software in small steps
and improving it based on feedback.

#### Scrum

Scrum is an Agile framework that uses sprints.

- Sprint: A fixed time to complete work.
- Backlog: A list of tasks.
- Daily Scrum: A short daily meeting.
- Review: Check the completed work.
- Retrospective: Discuss how to improve.

#### Kanban

Kanban uses a board to organize tasks.

The main columns are To Do, In Progress and Done.
It limits the number of tasks in progress.

#### Scrum vs Kanban

| Scrum | Kanban |
|---|---|
| Fixed sprints | Continuous work |
| Defined roles | No required roles |
| Required Scrum events | No required Scrum events |

### 1.4 Active Directory, IAM and LDAP

#### IAM

IAM stands for Identity and Access Management.
It manages users and their permissions.

It answers two questions:
- Who are you?
- What are you allowed to access?

#### LDAP

LDAP stands for Lightweight Directory Access Protocol.
It is used to search and access information in a
directory, such as users and groups.

#### Active Directory

Active Directory is a Microsoft directory service.
It stores and manages users, groups and computers.
#### How are they related?
IAM manages identities and access.
Active Directory stores user information.
LDAP allows applications to access directory information.

sources:
Atlassian – Scrum vs Kanban
Scrum Guide
Atlassian – Scrum vs Kanban
Scrum Guide
## Part 2: Spring Boot Changes

### Server Configuration

I changed the server port from 8080 to 8081.

| Server address | Connection tested | Result |
|---|---|---|
| 127.0.0.1 | 127.0.0.1 | Worked |
| 127.0.0.1 | localhost | Worked |
| localhost | localhost | Worked |
| 0.0.0.0 | localhost | Worked |
| 0.0.0.0 | Private IP | Worked |
| 0.0.0.0 | My phone on the same Wi-Fi | Worked |

### My Decision

I chose 0.0.0.0 because it allows other devices
on the same network to access my server.

I successfully tested the connection using my phone.

### Blockers

IntelliJ showed a JVM target 5 compiler error.

I used Maven through the terminal to run the
application successfully.
### Service Layer

I created CustomerService and FeedbackService
to separate the business logic from the controllers.

I used @Autowired to connect the controllers
to the services.

FeedbackService uses CustomerService to check
if the customer exists.

### My Decision

I chose 404 Not Found when the customerId
does not exist because the customer resource
cannot be found.

### Postman Testing

| Test | Status | Result |
|---|---|---|
| Create customer | 201 | Passed |
| Create linked feedback | 201 | Passed |
| Get feedback by ID | 200 | Passed |
| Get all feedback | 200 | Passed |
| Unknown customerId | 404 | Passed |
| Delete customer | 200 | Passed |
| Cascade deletion | 404 | Passed |

### Blockers

I faced an IntelliJ configuration problem.
The module language level was set to Java 5,
and Spring dependencies were not recognized.

I changed the language level to Java 17
and reloaded Maven.

The application compiled and ran successfully.

### What was difficult?

The difficult part was connecting the two
services and keeping the customer and feedback
relationship working.

There are no current coding blockers.
I used ChatGPT to help me understand the networking
concepts and organize my notes.
There are no current coding blockers.
I used ChatGPT to help me understand the networking
concepts and organize my notes.

## Postman Testing
I tested the Employee, Customer and Feedback APIs using Postman.
### EmployeeController
| Request | Response |
|---|---|
| GET /employees | 200 OK |
| POST /employees | 201 Created |
| GET /employees/{id} | 200 OK |
| PUT /employees/{id} | 200 OK |
| DELETE /employees/{id} | 202 Accepted |
| DELETE /employees?confirm=true | 202 Accepted |
| POST with empty name | 400 Bad Request |
| GET with unknown ID | 404 Not Found |
### CustomerController
| Request | Response |
|---|---|
| GET /customers | 200 OK |
| POST /customers | 201 Created |
| GET /customers/{id} | 200 OK |
| PUT /customers/{id} | 200 OK |
| DELETE /customers/{id} | 202 Accepted |
| GET /customers/{id}/feedback | 200 OK |
| POST with empty name | 400 Bad Request |
| GET with unknown ID | 404 Not Found |

### FeedbackController

| Request | Response |
|---|---|
| GET /feedback | 200 OK |
| POST /feedback | 201 Created |
| GET /feedback/{id} | 200 OK |
| PUT /feedback/{id} | 200 OK |
| DELETE /feedback/{id} | 202 Accepted |
| POST with empty message | 400 Bad Request |
| POST with invalid customer ID | 400 Bad Request |
| GET with unknown ID | 404 Not Found |

## What I learned
- 200 means the request was successful.
- 201 means a new resource was created.
- 202 means the request was accepted.
- 400 means the request data is invalid.
- 404 means the resource was not found.
## Task #710 – Request Headers

I updated the Feedback API to get the customer ID from the `X-Customer-Id` header instead of the request body.

### Postman Testing

| Test | Result |
|---|---|
| Valid customer ID | 201 Created |
| Missing header | 400 Bad Request |
| Empty header | 400 Bad Request |
| Invalid customer ID | 400 Bad Request |
| Empty comment | 400 Bad Request |
| Missing feedback type | 400 Bad Request |
| Lowercase header | 201 Created |
| Different IDs in header and body | 201 Created |

### Automatic Headers

- Content-Type: Type of data.
- Content-Length: Size of data.
- Host: Server address.

### What I Learned

- How to use `@RequestHeader`.
- The difference between headers and body.
- Header names are case-insensitive.
- Spring returns 400 when a required header is missing.
- The customer ID is taken from the header.

### Challenges

Understanding how to read and validate headers.

### Evidence

All testing screenshots are saved in the `Screenshots` folder.

