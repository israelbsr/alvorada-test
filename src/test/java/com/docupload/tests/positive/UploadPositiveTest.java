package com.docupload.tests.positive;

import com.docupload.tests.base.BaseTest;
import com.docupload.tests.pages.DocumentUploadPage;
import com.docupload.tests.utils.FileUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * UploadPositiveTest — the 4 highest-priority happy-path scenarios
 *   TC-P01  File selection enables the upload button (prerequisite for all flows)
 *   TC-P02  End-to-end processing completes and shows the extracted-data section
 *   TC-P03  All extracted fields are pre-populated after processing
 *   TC-P04  Full save flow completes successfully
 */
public class UploadPositiveTest extends BaseTest {

    private DocumentUploadPage page;
    private String validPdfPath;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        page         = new DocumentUploadPage(driver);
        validPdfPath = FileUtil.getTestFilePath("sample.pdf");
    }

    @Test(description = "TC-P01: Selecting a valid PDF enables the upload button and shows file info")
    public void selectingValidPdfEnablesUploadAndShowsFileInfo() {
        page.selectFile(validPdfPath);

        Assert.assertTrue(page.isUploadButtonEnabled(),
                "Upload button should be enabled after a valid PDF is selected");
        Assert.assertTrue(page.isFileInfoVisible(),
                "File info strip should appear after a valid PDF is selected");
        Assert.assertTrue(page.getDisplayedFileName().contains("sample.pdf"),
                "Selected file name should be displayed");
    }

    @Test(description = "TC-P02: Extracted data section appears after successful processing")
    public void extractedDataSectionAppearsAfterSuccessfulProcessing() {
        page.uploadAndWaitForResult(validPdfPath);

        Assert.assertTrue(page.isExtractedDataSectionVisible(),
                "Extracted data section should be visible once processing completes");
    }

    @Test(description = "TC-P03: All extracted data fields are pre-populated after processing")
    public void allExtractedFieldsArePrePopulated() {
        page.uploadAndWaitForResult(validPdfPath);

        Assert.assertFalse(page.getTitleValue().isEmpty(),       "Title should be pre-populated");
        Assert.assertFalse(page.getAuthorValue().isEmpty(),      "Author should be pre-populated");
        Assert.assertFalse(page.getDateValue().isEmpty(),        "Date should be pre-populated");
        Assert.assertFalse(page.getVersionValue().isEmpty(),     "Version should be pre-populated");
        Assert.assertFalse(page.getCategoryValue().isEmpty(),    "Category should be pre-populated");
        Assert.assertFalse(page.getDescriptionValue().isEmpty(), "Description should be pre-populated");
    }

    @Test(description = "TC-P04: Saving the extracted data shows a success message")
    public void savingDataShowsSuccessMessage() {
        page.uploadAndWaitForResult(validPdfPath);
        page.clickSaveButton();

        Assert.assertTrue(page.isSaveSuccessVisible(),
                "Success alert should be displayed after saving");
        Assert.assertTrue(page.getSaveSuccessText().toLowerCase().contains("success"),
                "Success message text should contain 'success'");
    }
}
