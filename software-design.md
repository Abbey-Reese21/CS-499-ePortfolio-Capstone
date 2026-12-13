---
layout: default
title: Software Design and Engineering
---

[Home](./) | [Code Review](code-review.html) | [Software Design](software-design.html) | [Algorithms](algorithms.html) | [Databases](databases.html)

## Software Design and Engineering: Travlr Getaways

**Code:** [Original (CS 465)](https://github.com/Abbey-Reese21/cs465-Fullstack/tree/main) | [Enhanced](https://github.com/Abbey-Reese21/cs465-Fullstack/tree/cs499-enhancement-one) | [Milestone narrative (Word)](artifacts/narratives/Reese_CS499_Milestone2_Narrative.docx)

### The Artifact

Travlr Getaways is a full stack travel booking application I built in CS 465: Full Stack Development I in 2026. It uses Node.js and Express for the server and REST API, Handlebars for the customer site, an Angular single-page application for administrators, and MongoDB for storage.

### Why I Selected It

It is a complete, multi-tier application, the kind of system I expect to support professionally. My code review showed that it worked but was not built to last: business logic sat inside route controllers, request data was saved without validation, error messages exposed database details, and anyone who registered could change or delete trips.

### What I Enhanced

- **Layered architecture:** I separated the API into a TripController, TripService, and TripRepository, so each layer has one responsibility and can change or be tested on its own.
- **Input validation:** the service accepts only an allowlist of eight trip fields, which blocks unexpected fields and NoSQL operator injection.
- **Role-based access control:** authentication and authorization are separate middleware. Only administrators can create, edit, or delete trips, and the role is checked against the database on every request, so a role change takes effect immediately, even for tokens already issued.
- **Centralized error handling:** errors are logged on the server, and clients receive safe, consistent messages. A duplicate email that once returned raw MongoDB details now returns only "Duplicate value."
- **Password security:** passwords use 210,000 PBKDF2 iterations (OWASP guidance), hashed asynchronously so logins do not block the server, and compared in constant time. Each account stores its own iteration count, so older accounts still work.
- **Login protection:** repeated login attempts are limited to five per 15 minutes, and wrong emails and wrong passwords return the same message, so attackers cannot discover which accounts exist.

### Incorporating Feedback

My instructor's review of the first version recommended login rate limiting, asynchronous password hashing, a plan for role changes on issued tokens, and automated tests. I implemented the first three and verified each one: the sixth failed login returns HTTP 429, a demoted administrator is refused immediately with the same token, and correct and incorrect passwords behave as expected after the hashing change. While making these changes, I also found and fixed a user enumeration weakness in the login messages.

### What I Learned

The refactor showed how much clearer code becomes when each piece has one job; adding validation meant changing only the service. I learned the middleware pattern of a function that returns a function, that Express identifies error handlers by their four parameters, and that a signed token carries the claims that were true when it was issued, which is why checking the current role matters. The hardest problems were environmental, such as a stale server process still running old code, and they taught me to troubleshoot methodically.

### Course Outcomes

- **Outcome 3 (fully met):** design trade-offs, such as accepting a slower login for far stronger password protection, and one database read per protected request for immediate role changes.
- **Outcome 4 (fully met):** layered architecture and industry-standard Express middleware.
- **Outcome 5 (fully met):** mitigations for broken access control, injection, information leakage, brute-force login attempts, and user enumeration.
- **Outcome 2 (partially met here):** the narrative and code review communicate the work, and the self-assessment completes this outcome.
- **Not yet met:** a full automated API test suite. Testing is demonstrated in the other two enhancements, and API tests are the next planned step for this artifact.
