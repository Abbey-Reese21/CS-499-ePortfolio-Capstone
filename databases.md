---
layout: default
title: Databases
---

[Home](./) | [Code Review](code-review.html) | [Software Design](software-design.html) | [Algorithms](algorithms.html) | [Databases](databases.html)

## Databases: Travlr Getaways MongoDB Layer

**Code:** [Original (CS 465)](https://github.com/Abbey-Reese21/cs465-Fullstack/tree/main) | [Enhanced](https://github.com/Abbey-Reese21/cs465-Fullstack/tree/cs499-enhancement-three) | [Milestone narrative (Word)](artifacts/narratives/Reese_CS499_Milestone4_Narrative.docx)

*The enhanced branch also includes the Software Design enhancement's security improvements, so it represents the final version of Travlr Getaways.*

### The Artifact

This enhancement focuses on the MongoDB database behind Travlr Getaways, the CS 465 application. The original database held only trips and users, stored prices as text, and supported only basic create, read, update, and delete queries.

### Why I Selected It

This artifact connects most directly to my goal of becoming a data analyst. The original database could not answer basic business questions such as revenue by month or the most popular destinations. The enhancement turned it into a database that is validated, efficient, and ready for reporting.

### What I Enhanced

- **Data model:** prices are stored as numbers, trip codes are unique, and a new bookings collection records the user, trip, date, travelers (1 to 20), status (confirmed or canceled), and the amount charged at booking time, so historical revenue stays accurate if prices change.
- **Targeted indexes:** one on booking date for monthly revenue and a compound index on trip and booking date for per-trip reports.
- **Aggregation reports:** revenue by month, bookings per trip, and the five most popular resorts, each excluding canceled bookings. These pipelines group and total data the way an analyst would with SQL or a pivot table.
- **Security:** reports are admin-only, the server calculates prices so clients cannot set their own, the user's identity comes from the verified token, and a NoSQL injection attempt using `{"$ne": null}` is rejected.

### Results

| Query for the last 90 days | Strategy | Documents examined | Time |
| --- | --- | --- | --- |
| Without index | Collection scan | 5,000 | 37 ms |
| With index | Index scan | 614 | 5 ms |

Automated tests load known bookings, including a canceled booking in the same month as confirmed ones, and confirm that each report returns the exact totals calculated by hand.

### Incorporating Feedback

My instructor's review of my plan asked me to define the bookings data model clearly, store the amount charged, choose indexes from real queries, measure them with explain("executionStats"), test against known bookings, and keep reports admin-only. Every one of these is part of the final enhancement. His later review recommended additional benchmark runs at several dataset sizes, tests for unauthorized access and price changes, resolving dependency warnings, and the Angular reports page and MongoDB Atlas migration; these are the next planned improvements.

### What I Learned

Aggregation pipelines showed me that a database can do much of the analysis before data ever reaches a spreadsheet. Writing tests taught me to choose test data deliberately, such as using the fifteenth of each month because MongoDB groups dates in UTC. When the Jest test runner could not connect to MongoDB, I narrowed the cause step by step and switched to Node's built-in test runner, which resolved it.

### Course Outcomes

- **Outcome 3 (fully met):** indexes limited to the fields reports use, since they speed reads but slow writes, and price data stored deliberately for historical accuracy.
- **Outcome 4 (fully met):** aggregation pipelines, query analysis with explain(), and automated tests.
- **Outcome 5 (fully met):** admin-only reports, server-side pricing, token-based identity, injection protection, and a production guard on the seed scripts.
- **Not yet met:** deployment to MongoDB Atlas and the reports page in the admin interface.
