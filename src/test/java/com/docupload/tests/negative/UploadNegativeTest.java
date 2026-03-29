package com.docupload.tests.negative;

import com.docupload.tests.base.BaseTest;
import com.docupload.tests.pages.DocumentUploadPage;
import com.docupload.tests.utils.FileUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * UploadNegativeTest — the 4 highest-priority error and edge-case scenarios
 *   TC-N01  Invalid file type is rejected (core input validation)
 *   TC-N02  File exceeding 10 MB is rejected (size-limit enforcement)
 *   TC-N03  Extraction failure shows the error section (error-path handling)
 *   TC-N04  Saving with an empty required title shows a validation error
 */
public class UploadNegativeTest extends BaseTest {

    private DocumentUploadPage page;
    private static final String OVERSIZED_FILE_NAME = "oversized-test.pdf";

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page = new DocumentUploadPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupTempFiles() {
        FileUtil.deleteTempFile(OVERSIZED_FILE_NAME);
    }

    @Test(description = "TC-N01: Uploading a non-PDF file shows an invalid-type error")
    public void uploadingInvalidFileTypeShowsError() {
        page.selectFile(FileUtil.getTestFilePath("document.txt"));

        Assert.assertTrue(page.isUploadErrorVisible(),
                "An error alert should appear when a non-PDF file is selected");
        Assert.assertTrue(page.getUploadErrorText().toLowerCase().contains("pdf"),
                "Error message should specify that only PDF files are accepted");
        Assert.assertFalse(page.isUploadButtonEnabled(),
                "Upload button must stay disabled after an invalid file is selected");
    }

    @Test(description = "TC-N02: Uploading a file larger than 10 MB shows a size-limit error")
    public void uploadingOversizedFileShowsSizeLimitError() {
        String oversizedFilePath = FileUtil.createOversizedPdfFile(OVERSIZED_FILE_NAME, 11);
        page.selectFile(oversizedFilePath);

        Assert.assertTrue(page.isUploadErrorVisible(),
                "An error alert should appear when the selected file exceeds the 10 MB limit");
        String errorText = page.getUploadErrorText().toLowerCase();
        Assert.assertTrue(errorText.contains("size") || errorText.contains("limit") || errorText.contains("mb"),
                "Error message should reference the file size constraint");
        Assert.assertFalse(page.isUploadButtonEnabled(),
                "Upload button must stay disabled when the file exceeds the size limit");
    }

    @Test(description = "TC-N03: Extraction failure displays the error section with a message")
    public void extractionFailureDisplaysErrorSection() {
        page.enableSimulateExtractionFailure();
        page.uploadAndWaitForResult(FileUtil.getTestFilePath("sample.pdf"));

        Assert.assertTrue(page.isExtractionErrorSectionVisible(),
                "Extraction error section must be shown when the API returns a failure");
        Assert.assertFalse(page.getExtractionErrorMessage().isEmpty(),
                "Extraction error message should not be empty");
    }

    @Test(description = "TC-N04: Saving with an empty title field shows a validation error")
    public void savingWithEmptyTitleShowsValidationError() {
        page.uploadAndWaitForResult(FileUtil.getTestFilePath("sample.pdf"));

        page.clearAndTypeTitle("");
        page.clickSaveButton();

        Assert.assertFalse(page.getTitleErrorText().isEmpty(),
                "An inline validation error should appear for the required Title field");
        Assert.assertTrue(page.isSaveSuccessHidden(),
                "Success message must NOT appear when required field validation fails");
    }
}
