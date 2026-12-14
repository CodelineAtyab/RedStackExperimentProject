# NOTES.md

## Part 1: Reading
Sources: Cloudflare Learning Center, Wikipedia, GeeksforGeeks, Atlassian, Scrum Guide, Microsoft Learn.

**Networking**
- Private IP: used inside a local network (192.168.x.x). Public IP: unique on the internet (8.8.8.8).
- Static IP never changes. Dynamic IP is given by DHCP and can change. My router gives my laptop a dynamic one.
- DHCP server (router) hands out IPs. DHCP client (my laptop) asks for one.
- 127.0.0.1 / localhost: only my laptop. Private IP: devices on the same Wi-Fi. 0.0.0.0: all interfaces.
- A colleague's localhost is their own laptop, not mine. A dynamic IP can change after a reboot, so a shared link breaks.

**SDLC**
- Requirements and planning: find out what to build. SRS: what the system must do. SDS: how it will be built. SLA: service promise, for example 99.9 percent uptime.
- Design, develop, test, deploy, maintain. This issue is in the develop phase, and the requirements came from the issue's user story.

**Agile, Scrum, Kanban**
- Agile: build in small steps and adapt to feedback.
- Scrum: sprints, backlog, daily stand-up, review, retrospective. Kanban: a board with columns and a limit on work in progress.
- Differences: Scrum has fixed sprints and Kanban is continuous. Scrum has defined roles and Kanban has none. Scrum fixes scope per sprint and Kanban accepts changes any time.

**IAM, LDAP, Active Directory**
- IAM manages who you are and what you may do. LDAP is a protocol to look up users. Active Directory is a Microsoft directory that stores users and groups.
- IAM is the idea, Active Directory stores the identities, and LDAP is how applications talk to it.

## Part 2: Spring Boot

**server.address results** (server.port=8081)

| Value | localhost / 127.0.0.1 | Private IP | Why |
|---|---|---|---|
| 127.0.0.1 | Worked | Refused | Loopback only, my laptop |
| localhost | Worked | Refused | Same as 127.0.0.1 |
| Private IP | Refused | Worked | Listens only on the Wi-Fi interface |
| 0.0.0.0 | Worked | Worked | Listens on all interfaces |

**Recommended: `server.address=0.0.0.0`.** Colleagues can reach it, and it keeps working when my private IP changes.

**Unknown customerId:** I return 400 Bad Request, "Customer does not exist", because the request body has an invalid id.

**Blockers:** The file `customerService.java` had a lowercase c, which caused a compile error, and I renamed it. The project also had no service classes, so I created `CustomerService` and `FeedbackService`.