---
layout: default
title: Algorithms and Data Structures
---

[Home](./) | [Code Review](code-review.html) | [Software Design](software-design.html) | [Algorithms](algorithms.html) | [Databases](databases.html)

## Algorithms and Data Structures: StockTrack

**Code:** [Original (CS 360)](https://github.com/Abbey-Reese21/CS-499-ePortfolio-Capstone/tree/main/artifacts/stocktrack/original) | [Enhanced](https://github.com/Abbey-Reese21/CS-499-ePortfolio-Capstone/tree/main/artifacts/stocktrack/enhanced) | [Milestone narrative (Word)](artifacts/narratives/Reese_CS499_Milestone3_Narrative.docx)

### The Artifact

StockTrack is an Android inventory application written in Java for CS 360: Mobile Architecture and Programming in 2026. Users log in, manage inventory items and quantities, and receive SMS alerts. Data is stored in a local SQLite database.

### Why I Selected It

Inventory tracking is a practical problem where data structure choices have visible consequences. The original app relied entirely on a list: finding an item meant scanning every item, there was no efficient way to find low-stock items, and alerts fired only at zero, with no warning before an item ran out.

### What I Enhanced

- **HashMap index** from item ID to item, for constant-time average lookup, update, and removal.
- **Indexed min-heap** ordered by quantity, so the lowest-stock item is always at the root. A second HashMap tracks each item's position in the heap, so a quantity change finds the item instantly and restores heap order in logarithmic time.
- **Low-stock query** that walks the heap from the root and skips branches above the threshold, without removing anything.
- **Alert-once logic** with a HashSet, so each item alerts once when it falls to five or fewer and resets when restocked.
- **Defensive fixes** from the code review: invalid quantity input no longer crashes the app, and the hard-coded phone number is a named constant.

| Operation | Original | Enhanced |
| --- | --- | --- |
| Find item by ID | O(n) list scan | O(1) average (HashMap) |
| Update a quantity | O(n) to find the item | O(1) average to find + O(log n) to reorder the heap |
| Add or remove an item | O(n) to find the item | O(log n) heap insert or removal + O(1) average map update |
| Get the lowest-stock item | O(n) scan | O(1) (heap root) |
| List all low-stock items | O(n) scan | O(k), where k is the number of low-stock items |

The extra structures use O(n) additional memory, a deliberate trade for faster lookups and updates.

### Results

JUnit tests confirm that the heap returns the lowest item, that indexed updates reorder it correctly, and that alerts fire once and reset on restock. A benchmark at 100, 1,000, and 10,000 items asserted that the heap returns exactly the same low-stock items as a full scan. At 10,000 items, lookup by ID took about 1.9 microseconds with the HashMap versus 770 microseconds with a list scan.

### Incorporating Feedback

My instructor recommended prioritizing the HashMap and min-heap over adding more structures, so I set aside the planned trie and focused on a smaller, thoroughly tested design. His later review suggested separating O(1) map operations from O(log n) heap operations, which the table above now does. He also recommended averaging repeated benchmark runs, testing different shares of low-stock items, and keeping alert history after the app restarts; these are the next planned improvements.

### What I Learned

An index is only useful if it is never wrong. Putting every index update inside a single swap method kept heap positions accurate automatically. I also learned that timing alone does not make a fair benchmark: asserting that both approaches return identical results is what makes the comparison trustworthy, and single timings are noisy because Java's just-in-time compiler warms up during the first runs.

### Course Outcomes

- **Outcome 3 (fully met):** data structures chosen by access pattern, with memory traded for speed and complexity documented for every operation.
- **Outcome 4 (fully met):** Java collections, JUnit tests, and an empirical benchmark supporting the analysis.
- **Outcome 5 (partially met):** input handling is safer, but StockTrack still stores passwords in plain text, which falls outside this category and would be addressed in a security-focused revision.
