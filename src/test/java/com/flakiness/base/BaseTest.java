package com.flakiness.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Base test class providing WebDriver setup and teardown
 */
public abstract class BaseTest {

    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);
    protected WebDriver driver;
    protected WebDriverWait wait;

    // Demo app URL - change this to your actual server URL
    protected static final String BASE_URL = "file:///" +
            System.getProperty("user.dir").replace("\\", "/") +
            "/demo-app/index.html";

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logger.info("Setting up WebDriver");

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0)); // Disable implicit waits

        logger.info("WebDriver initialized successfully");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            captureFailureDetails(result.getName());
        }
        if (driver != null) {
            logger.info("Closing WebDriver");
            driver.quit();
        }
    }

    private void captureFailureDetails(String testName) {
        if (driver instanceof TakesScreenshot) {
            try {
                File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                Path dest = Paths.get("target", "screenshots", testName + "_" + timestamp + ".png");
                Files.createDirectories(dest.getParent());
                Files.copy(screenshot.toPath(), dest);
                logger.error("Screenshot saved to: {}", dest.toAbsolutePath());

                Path sourceDest = Paths.get("target", "screenshots", testName + "_" + timestamp + ".html");
                Files.write(sourceDest, driver.getPageSource().getBytes());
                logger.error("Page source saved to: {}", sourceDest.toAbsolutePath());
            } catch (IOException e) {
                logger.error("Failed to capture failure details: {}", e.getMessage());
            }
        }
    }

    /**
     * Navigates to the base URL and prepares the environment
     */
    protected void navigateToStartPage() {
        driver.get(BASE_URL);
        logger.info("Navigated to: {}", BASE_URL);

        // Wait for page load
        wait.until(d -> ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")
                .equals("complete"));

        // Inject global style to override event log visibility permanently
        try {
            String css = ".event-log { display: none !important; visibility: hidden !important; opacity: 0 !important; pointer-events: none !important; }";
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "var style = document.createElement('style');" +
                            "style.type = 'text/css';" +
                            "style.innerHTML = arguments[0];" +
                            "document.head.appendChild(style);",
                    css);
            logger.info("Injected CSS to hide event log");
        } catch (Exception e) {
            logger.warn("Failed to inject CSS to hide event log: " + e.getMessage());
        }
    }

    /**
     * Navigate to a specific tab in the demo application
     */
    protected void navigateToTab(String tabName) {
        navigateToStartPage();
    }
}
