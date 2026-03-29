package com.docupload.tests.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.docupload.tests.base.BaseTest;
import com.docupload.tests.utils.TestLogger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportListener — TestNG suite + test listener that produces a
 * ExtentReports dashboard HTML file after every test run.
 * Report location:
 *   target/extent-reports/DocumentUpload_YYYY-MM-DD_HH-mm-ss.html
 * Register this listener in testng.xml — no annotations required.
 */
public class ExtentReportListener implements ISuiteListener, ITestListener {

    private static ExtentReports extent;

    // ── Suite lifecycle ──────────────────────────────────────────────────────

    @Override
    public void onStart(ISuite suite) {
        String timestamp  = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String reportDir  = "target/extent-reports/";
        new File(reportDir).mkdirs();
        String reportPath = reportDir + "DocumentUpload_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        configureReporter(spark);

        extent = new ExtentReports();
        extent.attachReporter(spark);
        populateSystemInfo(suite.getName());

        System.out.println("\n[ExtentReports] Report will be written to: " + new File(reportPath).getAbsolutePath() + "\n");
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
        }
    }

    // ── Test lifecycle ───────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        String testName    = (description != null && !description.isEmpty())
                ? description
                : result.getMethod().getMethodName();

        ExtentTest test = extent.createTest(testName);

        // Categorize by package (positive / negative)
        String className = result.getTestClass().getName();
        if (className.contains("positive")) {
            test.assignCategory("Positive Tests");
        } else if (className.contains("negative")) {
            test.assignCategory("Negative Tests");
        }

        test.assignAuthor("Israel");
        test.info("Class: <code>" + result.getTestClass().getName() + "</code> &nbsp;|&nbsp; "
                + "Method: <code>" + result.getMethod().getMethodName() + "</code>");

        TestLogger.setCurrentTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TestLogger.getCurrentTest().pass(
                "<b style='color:#2ecc71'>&#10004; Test Passed</b> — "
                + formatDuration(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TestLogger.getCurrentTest();
        test.fail("<b style='color:#e74c3c'>&#10008; Test Failed</b> — "
                + formatDuration(result));
        test.fail(result.getThrowable());
        attachScreenshot(test);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TestLogger.getCurrentTest();
        String reason = (result.getThrowable() != null)
                ? result.getThrowable().getMessage()
                : "No reason provided";
        test.skip("<b>Test Skipped:</b> " + reason);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void configureReporter(ExtentSparkReporter spark) {
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Document Upload — Alvorada");
        spark.config().setReportName("Document Upload");
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
        spark.config().setCss(
                // Widen the content area and sharpen the header colour
                ".brand-logo { color: #fff !important; font-weight: 700; }"
                + ".nav-wrapper { background: #1565c0 !important; }"
                + ".card-panel.white { border-radius: 8px; }"
                + "pre { background:#f4f6f8; border-radius:4px; padding:8px; font-size:12px; }"
        );
    }

    private void populateSystemInfo(String suiteName) {
        extent.setSystemInfo("OS",             System.getProperty("os.name") + " " + System.getProperty("os.version"));
        extent.setSystemInfo("User Name",      System.getProperty("user.name"));
        extent.setSystemInfo("Java Version",   System.getProperty("java.version"));
        extent.setSystemInfo("Browser",        "Google Chrome");

        boolean headed = "false".equalsIgnoreCase(System.getProperty("headless", "true"));
        extent.setSystemInfo("Execution Mode", headed ? "Headed (Visible)" : "Headless (CI)");
        extent.setSystemInfo("Suite",          suiteName);

        try {
            extent.setSystemInfo("Host Name", InetAddress.getLocalHost().getHostName());
        } catch (Exception ignored) {
            extent.setSystemInfo("Host Name", "N/A");
        }
    }

    private void attachScreenshot(ExtentTest test) {
        try {
            WebDriver driver = BaseTest.driverThreadLocal.get();
            if (driver instanceof TakesScreenshot) {
                String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                test.addScreenCaptureFromBase64String(base64, "Failure Screenshot");
            }
        } catch (Exception e) {
            test.warning("Screenshot could not be captured: " + e.getMessage());
        }
    }

    private String formatDuration(ITestResult result) {
        long ms = result.getEndMillis() - result.getStartMillis();
        return String.format("duration: <b>%d ms</b>", ms);
    }
}
