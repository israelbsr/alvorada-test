package com.docupload.tests.pages;

import com.docupload.tests.utils.SlowDown;
import com.docupload.tests.utils.TestLogger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Paths;
import java.time.Duration;

/**
 * DocumentUploadPage — Page Object Model
 * Every interaction with the HTML page goes through this class:
 *   • Action methods log a step entry to the Extent report and then pause
 *     for {@link SlowDown#DELAY_MS} ms so a human observer can follow along
 *     when Chrome runs in headed mode.
 *   • Query / wait methods log info entries without adding extra delays
 *     (they already wait on explicit conditions).
 */
public class DocumentUploadPage {

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(15);

    private final WebDriver     driver;
    private final WebDriverWait wait;

    // ── Upload section ──────────────────────────────────────────────────────

    @FindBy(id = "upload-section")  private WebElement uploadSection;
    @FindBy(id = "file-input")      private WebElement fileInput;
    @FindBy(id = "upload-btn")      private WebElement uploadButton;
    @FindBy(id = "upload-error")    private WebElement uploadError;
    @FindBy(id = "file-name")       private WebElement fileNameDisplay;
    @FindBy(id = "file-size")       private WebElement fileSizeDisplay;
    @FindBy(id = "file-info")       private WebElement fileInfo;

    // ── Processing section ──────────────────────────────────────────────────

    @FindBy(id = "processing-section") private WebElement processingSection;
    @FindBy(id = "processing-status")  private WebElement processingStatus;

    // ── Extraction error section ────────────────────────────────────────────

    @FindBy(id = "extraction-error-section") private WebElement extractionErrorSection;
    @FindBy(id = "extraction-error-msg")     private WebElement extractionErrorMsg;
    @FindBy(id = "retry-btn")                private WebElement retryButton;

    // ── Extracted data form ─────────────────────────────────────────────────

    @FindBy(id = "extracted-data-section") private WebElement extractedDataSection;
    @FindBy(id = "doc-title")              private WebElement titleField;
    @FindBy(id = "doc-author")             private WebElement authorField;
    @FindBy(id = "doc-date")               private WebElement dateField;
    @FindBy(id = "doc-version")            private WebElement versionField;
    @FindBy(id = "doc-category")           private WebElement categorySelect;
    @FindBy(id = "doc-description")        private WebElement descriptionField;
    @FindBy(id = "title-error")            private WebElement titleError;
    @FindBy(id = "save-btn")               private WebElement saveButton;
    @FindBy(id = "reset-btn")              private WebElement resetButton;
    @FindBy(id = "save-success")           private WebElement saveSuccess;
    @FindBy(id = "save-error")             private WebElement saveError;

    // ── Test simulation toggles ─────────────────────────────────────────────

    @FindBy(id = "simulate-extraction-failure") private WebElement simulateExtractionFailureToggle;
    @FindBy(id = "simulate-save-failure")       private WebElement simulateSaveFailureToggle;

    // ────────────────────────────────────────────────────────────────────────

    public DocumentUploadPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, WAIT_TIMEOUT);
        PageFactory.initElements(driver, this);
    }

    // ── Upload actions ───────────────────────────────────────────────────────

    /**
     * Sends the absolute file path to the hidden file input.
     * Works for both visible and hidden inputs in Selenium.
     */
    public void selectFile(String absoluteFilePath) {
        String fileName = Paths.get(absoluteFilePath).getFileName().toString();
        TestLogger.step("Selecting file: <code>" + fileName + "</code>");
        fileInput.sendKeys(absoluteFilePath);
        SlowDown.step();
    }

    private void clickUploadButton() {
        TestLogger.step("Clicking <b>Upload &amp; Process</b> button");
        wait.until(ExpectedConditions.elementToBeClickable(uploadButton)).click();
        SlowDown.step();
    }

    // ── Upload state queries ─────────────────────────────────────────────────

    public boolean isUploadButtonEnabled() {
        return uploadButton.isEnabled();
    }

    public boolean isUploadSectionVisible() {
        return uploadSection.isDisplayed();
    }

    public boolean isUploadErrorVisible() {
        try {
            return uploadError.isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public String getUploadErrorText() {
        wait.until(ExpectedConditions.visibilityOf(uploadError));
        return uploadError.getText();
    }

    public String getDisplayedFileName() {
        return fileNameDisplay.getText();
    }

    public boolean isFileInfoVisible() {
        return fileInfo.isDisplayed();
    }

    // ── Processing state queries ─────────────────────────────────────────────

    public boolean isProcessingSectionVisible() {
        return processingSection.isDisplayed();
    }

    /**
     * Blocks until the processing spinner disappears (max {@link #WAIT_TIMEOUT}).
     * After this returns either the extracted-data or extraction-error section
     * will already be visible.
     */
    public void waitForProcessingToComplete() {
        TestLogger.info("&#9203; Waiting for document processing to complete…");
        wait.until(ExpectedConditions.invisibilityOf(processingSection));
        TestLogger.info("&#9989; Processing finished — result section now visible");
    }

    // ── Extraction error queries ─────────────────────────────────────────────

    public boolean isExtractionErrorSectionVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(extractionErrorSection));
            return extractionErrorSection.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getExtractionErrorMessage() {
        return extractionErrorMsg.getText();
    }

    // ── Extracted data form queries ──────────────────────────────────────────

    public boolean isExtractedDataSectionVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(extractedDataSection));
            return extractedDataSection.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isExtractedDataSectionHidden() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOf(extractedDataSection));
            return false;
        } catch (TimeoutException e) {
            return true;
        }
    }

    public String getTitleValue()       { return titleField.getAttribute("value"); }
    public String getAuthorValue()      { return authorField.getAttribute("value"); }
    public String getDateValue()        { return dateField.getAttribute("value"); }
    public String getVersionValue()     { return versionField.getAttribute("value"); }
    public String getDescriptionValue() { return descriptionField.getAttribute("value"); }

    public String getCategoryValue() {
        return new Select(categorySelect).getFirstSelectedOption().getAttribute("value");
    }

    public String getTitleErrorText() {
        return titleError.getText();
    }

    // ── Extracted data form actions ──────────────────────────────────────────

    public void clearAndTypeTitle(String value) {
        TestLogger.step("Editing document title → <code>" + value + "</code>");
        titleField.clear();
        titleField.sendKeys(value);
        SlowDown.step();
    }

    public void clickSaveButton() {
        TestLogger.step("Clicking <b>Save Data</b> button");
        saveButton.click();
        SlowDown.step();
    }

    // ── Save result queries ──────────────────────────────────────────────────

    public boolean isSaveSuccessVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(saveSuccess));
            return saveSuccess.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isSaveSuccessHidden() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOf(saveSuccess));
            return false;
        } catch (TimeoutException e) {
            return true;
        }
    }

    public String getSaveSuccessText() {
        return saveSuccess.getText();
    }

    // ── Test simulation helpers ──────────────────────────────────────────────

    /** Checks the hidden toggle so the mock returns an extraction failure. */
    public void enableSimulateExtractionFailure() {
        TestLogger.step("Enabling extraction-failure simulation (mock API error)");
        ((JavascriptExecutor) driver)
                .executeScript("document.getElementById('simulate-extraction-failure').checked = true;");
        SlowDown.step();
    }

    /** Checks the hidden toggle so the mock returns a save failure. */
    public void enableSimulateSaveFailure() {
        TestLogger.step("Enabling save-failure simulation (mock server error)");
        ((JavascriptExecutor) driver)
                .executeScript("document.getElementById('simulate-save-failure').checked = true;");
        SlowDown.step();
    }

    // ── Composite flows ──────────────────────────────────────────────────────

    /**
     * Selects a file, clicks Upload, then waits for the processing spinner to
     * disappear.  Convenience method used by many test methods.
     */
    public void uploadAndWaitForResult(String absoluteFilePath) {
        selectFile(absoluteFilePath);
        clickUploadButton();
        waitForProcessingToComplete();
    }
}
