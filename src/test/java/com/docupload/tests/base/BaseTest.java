package com.docupload.tests.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.time.Duration;

/**
 * BaseTest — uses ChromeDriver instance for every test method.  All test classes extend this class.
 * The page under test is the local mock UI served as a file
 */
public class BaseTest {

    protected WebDriver driver;

    /**
     * Thread-local driver reference exposed to the ExtentReportListener so it
     * can capture a screenshot when a test fails.  The listener reads this
     * value in onTestFailure (before @AfterMethod tears down the driver).
     */
    public static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    /** file:// URL pointing to the mock UI HTML page. */
    protected static final String PAGE_URL;

    static {
        File htmlFile = new File("src/main/resources/mock-ui/index.html");
        // Normalize path separators so file:// URL works on all OS
        PAGE_URL = "file:///" + htmlFile.getAbsolutePath().replace("\\", "/");
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "false"));

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=1280,900");
        } else {
            options.addArguments("--start-maximized");
        }

        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        // Allow local file access so the page can reference relative assets
        options.addArguments("--allow-file-access-from-files");

        driver = new ChromeDriver(options);
        driverThreadLocal.set(driver);
        //
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.get(PAGE_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
        driverThreadLocal.remove();
    }
}
