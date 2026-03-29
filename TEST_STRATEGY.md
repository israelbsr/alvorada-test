# Test Strategy — Document Upload 

## 1. Feature Overview

Users can upload PDF files through a web frontend. A backend API processes each
file, extracts structured metadata (title, author, date, version, category,
description), and returns it to the UI. 

Key technical characteristics that influence testing:
- Processing is asynchronous and takes several seconds.
- Extraction failures are a known, expected failure mode.

---

## 2. Risk & Value Assessment

| Risk area                              | Impact | Likelihood | Priority |
|----------------------------------------|--------|------------|----------|
| User uploads wrong file type           | High   | High       | P1       |
| User uploads oversized file            | Medium | Medium     | P1       |
| Processing spinner blocks UI           | High   | Medium     | P1       |
| Extracted data not displayed correctly | High   | Medium     | P1       |
| Save silently fails with no feedback   | High   | Medium     | P1       |
| Required-field validation bypassed     | Medium | Low        | P2       |
| API extraction failure — no recovery   | High   | Medium     | P1       |
| User cannot edit pre-populated fields  | Medium | Low        | P2       |

P1 risks are covered first; P2 risks are included where automation cost is low.

---

## 3. Test Scope

### 3.1 In Scope (Automated)

| #  | Test ID | Scenario |
|----|---------|----------|
| 1  | TC-P01  | Valid PDF enables upload button and shows file info |
| 2  | TC-P02  | Extracted data section appears after successful processing |
| 3  | TC-P03  | All extracted fields are pre-populated |
| 4  | TC-P04  | Saving shows success message |
| 5  | TC-N01  | All non-PDF types rejected (data-driven, 4 types) |
| 6  | TC-N02  | File > 10 MB rejected with size-limit error |
| 7  | TC-N03  | Extraction failure shows error section + message |
| 8  | TC-N04  | Save with empty title shows inline validation error |

### 3.2 Out of Scope (for this assignment)

- Actual PDF parsing fidelity (requires real backend integration tests)
- Authentication / authorization 
- Performance / load testing
- Mobile / cross-browser matrix (only Chrome is targeted here)
- File drag-and-drop interaction (Selenium drag/drop on local file is OS-limited)
- More file type validations

---

## 4. Test Design Approach

### 4.1 Page Object Model (POM)

All element locators and interaction methods live in `DocumentUploadPage.java`.
Test classes contain only assertion logic. This means:

- A single locator change requires only one file to be updated.
- Test readability improves — tests read as English sentences.

### 4.2 Explicit Waits for Async Behavior

The processing step is inherently asynchronous (~2.5 s). Tests use
`WebDriverWait.until(ExpectedConditions.invisibilityOf(processingSection))`
to block until the spinner disappears before asserting outcomes. This avoids
fragile `Thread.sleep` calls.

### 4.3 Failure Simulation via Hidden Toggles

The mock UI exposes two hidden checkboxes:
- `#simulate-extraction-failure` — causes the mock API to return an error.
- `#simulate-save-failure` — causes the mock save to return a server error.

Tests enable these via JavaScript execution in the browser, keeping them
completely invisible to end-users. This pattern is intentional: it avoids
network mocking complexity while still exercising the full UI error-handling
paths.

### 4.4 Synthetic Files for Edge Cases

A 10+ MB file is created programmatically in `FileUtil.createOversizedPdfFile()`
rather than being committed to the repository. This avoids overloading the repo and
makes the size threshold easy to adjust.

---

## 5. Technology Choices

| Concern               | Choice                   | Rationale |
|-----------------------|-------------------------|-----------|
| Browser automation    | Selenium WebDriver      | Industry standard |
| Browser              | Chrome (headless mode)   | Fast, CI-compatible |
| Driver management    | WebDriverManager         | Removes manual ChromeDriver maintenance |
| Test framework       | TestNG                   | Flexible grouping, data providers, parallel support |
| Build / dependency   | Maven                    | Standard Java build tool |
| Mock backend         | Inline JavaScript (HTML) | Zero infrastructure; fast |

---

## 6. Test Execution Model

```
mvn test
  └─ Surefire picks up src/test/resources/testng.xml
       ├─ "Positive Tests" group → 4 test methods
       └─ "Negative Tests" group → 4 test methods 
```

Each `@Test` method gets a fresh browser via `@BeforeMethod` in `BaseTest`.
Isolation is complete — no shared state between tests.

---

## 7. Entry & Exit Criteria

**Entry criteria:**
- Mock UI HTML page is reachable as a `file://` URL on the test machine.
- Chrome browser is installed (WebDriverManager downloads the matching driver automatically).
- Maven and Java are available.

**Exit criteria:**
- All 8 test cases pass with no failures.
- TestNG HTML report is generated in `target/surefire-reports/`.

---

## 8. Defect Classification

| Severity | Example |
|----------|---------|
| Critical | Upload button never becomes enabled after valid PDF selection |
| High     | Extraction failure shows success screen instead of error |
| Medium   | Pre-populated field value does not match API response |
| Low      | Success message text contains a typo |

---

## 9. What to Automate Next (Backlog)

1. **Real API contract tests** (e.g. REST Assured) — verify actual request/response schemas.
2. **Cross-browser smoke suite**
3. **Visual regression** — screenshot comparison for the extracted-data card.
4. **Performance gate** — assert that the processing section appears within 5 s on a slow network.
5. **Add validations** — Several extensions should be validated and also data manipulation if needed.
