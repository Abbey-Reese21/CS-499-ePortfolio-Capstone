---
layout: default
title: Code Review
---

[Home](./) | [Code Review](code-review.html) | [Software Design](software-design.html) | [Algorithms](algorithms.html) | [Databases](databases.html)

## Code Review

Before enhancing any code, I recorded a code review of both artifacts, the same practice development teams use to find defects and agree on improvements before work begins. Using the CS 499 code review checklist, the video covers three things for each category:

- **Existing functionality:** what the original code does, demonstrated in the running applications.
- **Code analysis:** weaknesses in structure, logic, efficiency, security, testing, and documentation.
- **Planned enhancements:** the changes I would make and how they align with the five course outcomes.

<iframe width="720" height="405" src="https://www.youtube-nocookie.com/embed/npUs2Nc5W28" title="CS 499 Code Review" frameborder="0" allow="accelerometer; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>

[Watch the code review on YouTube](https://youtu.be/npUs2Nc5W28)

| Category | Artifact reviewed | Key findings |
| --- | --- | --- |
| Software Design and Engineering | Travlr Getaways (CS 465) | Business logic in controllers, no input validation, no user roles, leaked error details |
| Algorithms and Data Structures | StockTrack (CS 360) | Linear scans by list position, no search or sorting, alerts only at zero |
| Databases | Travlr Getaways MongoDB layer (CS 465) | Prices stored as text, no bookings data, no reporting queries |
