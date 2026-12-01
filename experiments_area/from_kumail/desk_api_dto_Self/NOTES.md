1. HTTP Basic & RBAC: Spring Security `InMemoryUserDetailsManager` (`admin:admin123` = `ADMIN`, `customer:customer123` =
   `CUSTOMER`) with stateless `httpBasic` and CSRF disabled; `GET/POST /feedbacks` allow both roles, `DELETE /feedbacks/{id}` is
   `ADMIN` only (Source: Spring Security Docs).
2. Auth vs Authz & HTTP Basic: Authentication ("who are you?") fails with `401 Unauthorized`; Authorization ("what may you
   do?") fails with `403 Forbidden`; `Authorization: Basic ...` is Base64-encoded (`username:password`), not encrypted.
3. Basic vs Session vs JWT: HTTP Basic sends credentials every request (stateless); Sessions store state on the server and
   send a `JSESSIONID` cookie; JWT (`header.payload.signature`) is a self-contained signed token verified without server session
   lookup.
4. OAuth: Lets a **Client** (app) access a **Resource Owner's** (user's) data without sharing their password, using tokens
   issued by an **Authorization Server**.
