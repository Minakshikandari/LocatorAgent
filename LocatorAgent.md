# Locator + POM Generation Pipeline

## Overview

Writing and maintaining Selenium locators and Page Object classes by
hand is slow, and it's one of the most common sources of flaky tests —
a locator that "worked when I wrote it" quietly breaks the moment a
class name or DOM structure changes.

This pipeline solves that with two agents that run in sequence:

1. **Locator Agent** — scans a live web page and picks the most
   reliable locator for every meaningful element (inputs, buttons,
   links, selects, textareas), ranked by how stable that attribute
   typically is. Results are exported to an Excel file.
2. **POM Agent** — reads that same locator data and automatically
   generates a ready-to-use Java Page Object class, with one field and
   one action method per element.

The two stages hand off through a plain Excel file rather than only
running back-to-back in memory. That's deliberate: it lets a QA
engineer review what was found — and catch a bad locator — before any
code gets generated, and it lets either stage run independently later
(e.g. regenerating a Page Object from last week's spreadsheet without
re-scanning the live site).

## Architecture

| Class | Responsibility | Input | Output |
|---|---|---|---|
| `DriverFactory` | Creates and configures the WebDriver | none | `WebDriver` instance |
| `LocatorGenerator` | Scans the DOM and scores a candidate locator for each element | `WebDriver` | List of scored locators |
| `LocatorInfo` | Data object carrying one element's tag, text, id, name, xpath, and score | — | — |
| `ExcelWriter` | Writes the scored locator list to a spreadsheet | List of scored locators | `locator-ranking.xlsx` |
| `LocatorAgent` | Entry point — takes a URL and drives the full scan-to-output flow | URL | Excel file + generated Page Object file |
| `POMGenerator` | Converts locator data into a Page Object class, either straight from a scan or from a saved Excel file | List of scored locators, or `.xlsx` | One Page Object `.java` file |

**Scoring approach, in brief:** locators are picked in priority order —
`id` first (most stable, rarely changes), then `data-testid`, `name`,
`aria-label`, visible text, `placeholder`, and `class` last (least
stable, since class names shift with styling changes and can match
multiple elements). Anything that only matches via a bare tag name is
flagged as low-confidence rather than trusted automatically.

## Workflow

```mermaid
flowchart TD
    A[Enter URL] --> B[LocatorAgent scans the page<br/>DriverFactory + LocatorGenerator]
    B --> C[Locator data exported<br/>ExcelWriter to locator-ranking.xlsx]
    C --> D[POM agent reads locator data<br/>POMGenerator - live list or saved xlsx]
    D --> E[Page object generated<br/>LoginPage.java written to pages/]
```

Steps C and D are decoupled on purpose — the Excel file is a real
checkpoint, not just an internal hand-off. A human can review it, edit a
locator, or hold off on generating code, and step D can be re-run later
against a saved Excel file without repeating step B.
