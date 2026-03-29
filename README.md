# Document Upload & Data Extraction — QA Automation

A self-contained Selenium + TestNG test suite for the **Document Upload &
Data Extraction** feature, built as a QA assignment deliverable.

---

## Project Structure

```
automation/
├── pom.xml                                         # Maven build descriptor
├── TEST_STRATEGY.md                                # Test strategy document
├── README.md                                       # This file
│
├── src/main/resources/mock-ui/
│   └── index.html                                  # Standalone mock UI (no server needed)
│
└── src/test/
    ├── java/com/docupload/tests/
    │   ├── base/
    │   │   └── BaseTest.java                       # WebDriver lifecycle (setup/teardown)
    │   ├── pages/
    │   │   └── DocumentUploadPage.java             # Page Object Model
    │   ├── positive/
    │   │   └── UploadPositiveTest.java             # 4 highest-priority happy-path test cases
    │   ├── negative/
    │   │   └── UploadNegativeTest.java             # 4 highest-priority error/edge-case test cases
    │   └── utils/
    │       └── FileUtil.java                       # File helpers (paths, large-file generator)
    │
    └── resources/
        ├── testng.xml                              # TestNG suite definition
        └── testfiles/
            ├── sample.pdf                          # Minimal valid PDF (extension check passes)
            ├── document.txt                        # Invalid type — plain text
            ├── image.jpg                           # Invalid type — JPEG image
            ├── spreadsheet.xlsx                    # Invalid type — Excel
            └── archive.zip                         # Invalid type — ZIP archive
```

---

## Prerequisites to install

| Requirement   | Version       | Notes                                                              |
|---------------|---------------|--------------------------------------------------------------------|
| Java (JDK)    | latest stable | `java --version` to verify                                         |
| Apache Maven  | latest stable | `mvn -version` to verify                                           |
| Google Chrome | Latest stable | WebDriverManager downloads the matching ChromeDriver automatically |
| Add variables | to Win Path   | JAVA_HOME and MAVEN_HOME                                           |

> **No running server is required.** The mock UI is loaded directly from disk
> as a `file://` URL by each test.

---

## How to Run the Tests

### 1. Clone / unzip the project

```bash
cd qa-assignment_latest/automation
```

### 2. Run the full test suite

```bash
mvn test
```

Maven's Surefire plugin reads `src/test/resources/testng.xml` and executes all
 tests. Chrome runs in **headless mode** by default, so no browser window opens.

### 3. Run only positive or only negative tests

```bash
mvn test -Psingle -Dtest=UploadPositiveTest
mvn test -Psingle -Dtest=UploadNegativeTest
```

### 4. Run a single test method

Use the `-Psingle` profile to bypass the TestNG suite file, then name the
method with `ClassName#methodName`:

```bash
# Positive tests (4)
mvn test -Psingle -Dtest=UploadPositiveTest#selectingValidPdfEnablesUploadAndShowsFileInfo
mvn test -Psingle -Dtest=UploadPositiveTest#extractedDataSectionAppearsAfterSuccessfulProcessing
mvn test -Psingle -Dtest=UploadPositiveTest#allExtractedFieldsArePrePopulated
mvn test -Psingle -Dtest=UploadPositiveTest#savingDataShowsSuccessMessage

# Negative tests (4)
mvn test -Psingle -Dtest=UploadNegativeTest#uploadingInvalidFileTypeShowsError
mvn test -Psingle -Dtest=UploadNegativeTest#uploadingOversizedFileShowsSizeLimitError
mvn test -Psingle -Dtest=UploadNegativeTest#extractionFailureDisplaysErrorSection
mvn test -Psingle -Dtest=UploadNegativeTest#savingWithEmptyTitleShowsValidationError
```

### 5. Run with a visible Chrome window (headed mode)

Pass `-Dheadless=false` to any command — no code changes required:

```bash
# Watch a single method run in a real browser window
mvn test -Psingle -Dtest=UploadPositiveTest#savingDataShowsSuccessMessage -Dheadless=false

# Watch the full suite in headed mode
mvn test -Dheadless=false
```

Chrome will open maximized for every test so you can watch each step execute
in real time. The browser window closes automatically after each test method.

---

## Viewing Test Reports

After running, TestNG generates reports in:

```
target/surefire-reports/
├── index.html          ← open in a browser for a summary
└── emailable-report.html
```

Also available:
```
target/surefire-reports/TEST-*.xml   ← JUnit-compatible XML (CI-friendly)
```

---

## Assumptions

1. **Mock backend via JavaScript** — There is no real server. The HTML page
   simulates a 2.5-second processing delay and returns hard-coded mock data.
   Two hidden checkboxes (`#simulate-extraction-failure`,
   `#simulate-save-failure`) let tests trigger error scenarios without any
   network interception.

2. **File-type validation is extension-based** — The UI checks `file.name`
   extension, not MIME type or magic bytes. The `sample.pdf` test resource is a
   minimal text-format PDF (valid for this purpose).

3. **10 MB upload limit** — The UI enforces a `MAX_FILE_SIZE_MB = 10` constant.
   The oversized-file test creates an 11 MB file at runtime in the system temp
   directory; it is deleted after the test method completes.

4. **Chrome only** — Tests target Chrome. WebDriverManager handles driver
   downloads automatically; no manual ChromeDriver installation is needed.

5. **Sequential execution** — Tests run sequentially. Each
   test method gets a fresh browser instance, so there is no shared state.

6. **Title is the only required field** — Based on the form markup, only
   `doc-title` carries a `required` attribute. Other fields are optional.

---

## Technical Decisions

### Page Object Model (POM)
All Selenium element locators and interaction methods are encapsulated in
`DocumentUploadPage.java`. Test classes contain only business-logic assertions.
This single-responsibility split makes locator changes require only one file
edit.

### Explicit Waits over Thread.sleep
Processing is asynchronous. `WebDriverWait.until(invisibilityOf(processingSection))`
is used to block until the spinner disappears — no arbitrary sleep values.

### Headless Chrome
Tests run headless by default to support CI environments without a display
server. 

---


