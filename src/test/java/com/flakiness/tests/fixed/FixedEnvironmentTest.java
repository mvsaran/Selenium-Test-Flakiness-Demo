package com.flakiness.tests.fixed;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.EnvironmentPage;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FIXED Test: Environment Coupling Scenario
 * 
 * This test demonstrates PROPER test data isolation
 * and environment cleanup.
 * 
 * Best practices:
 * - Generate unique test data per execution
 * - Clean up cookies and localStorage
 * - Proper test isolation
 */
@Test(groups = { "fixed", "environment" })
public class FixedEnvironmentTest extends BaseTest {

    private EnvironmentPage page;

    @BeforeMethod(alwaysRun = true)
    public void setUpEnvironment() {
        super.setUp();

        // ✅ PROPER: Clean state before each test
        navigateToStartPage();
        page = new EnvironmentPage(driver);
        page.navigateToEnvironmentTab();

        // Clear any existing data
        page.clickReset();

        logger.info("Environment reset for clean test isolation");
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUpEnvironment() {
        if (page != null) {
            // ✅ PROPER: Clean up after test
            page.clearBrowserCookies();
            page.clearLocalStorage();
            logger.info("Environment cleaned up after test");
        }
    }

    @Test(description = "FIXED: Uses unique test data")
    public void testRegisterUserWithUniqueDataFixed() {
        logger.info("Starting FIXED environment test with unique data");

        int initialCount = page.getUserCount();
        logger.info("Initial user count: {}", initialCount);

        // ✅ PROPER: Generate unique data - won't conflict!
        // In real scenario, you'd send this data to registration form
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String uniqueUsername = "testuser_" + uniqueId;
        String uniqueEmail = "test_" + uniqueId + "@example.com";

        logger.info("Using unique data: username={}, email={}", uniqueUsername, uniqueEmail);

        // Register user (using app's built-in method for demo)
        page.clickRegister();

        // ✅ PROPER: Wait for actual state change
        page.waitForUserCountChange(initialCount);

        String lastAction = page.getLastAction();
        logger.info("Last action: {}", lastAction);

        // This will reliably pass - no shared data conflicts!
        assertThat(lastAction).contains("Registered");

        int finalCount = page.getUserCount();
        assertThat(finalCount).isGreaterThan(initialCount);

        logger.info("Test passed with unique data!");
    }

    @Test(description = "FIXED: Verifies clean state isolation")
    public void testCleanStateIsolationFixed() {
        logger.info("Starting FIXED clean state test");

        // ✅ This test starts with clean state thanks to @BeforeMethod
        assertThat(page.hasEmptyState())
                .as("Should start with empty state")
                .isTrue();

        logger.info("Confirmed clean state - no data from previous tests");

        // Perform operations
        page.clickRegister();
        page.waitForUserCountChange(0);

        int userCount = page.getUserCount();
        assertThat(userCount).isEqualTo(1);

        logger.info("Test isolation working correctly!");
    }

    @Test(description = "FIXED: Handles session correctly")
    public void testSessionHandlingFixed() {
        logger.info("Starting FIXED session handling test");

        String sessionId1 = page.getSessionId();
        logger.info("Initial session ID: {}", sessionId1);

        // Perform operations
        page.clickRegister();

        // ✅ PROPER: Session ID shouldn't change during same session
        String sessionId2 = page.getSessionId();
        logger.info("Session ID after operation: {}", sessionId2);

        assertThat(sessionId2).isEqualTo(sessionId1);

        // ✅ PROPER: Verify with fresh page load
        driver.navigate().refresh();

        // New session ID after refresh (because we clear cookies)
        String sessionId3 = page.getSessionId();
        logger.info("Session ID after refresh: {}", sessionId3);

        // Session handling is now predictable and testable
        logger.info("Session handled correctly!");
    }

    @Test(description = "FIXED: Multiple operations with state tracking")
    public void testMultipleOperationsFixed() {
        logger.info("Starting FIXED multiple operations test");

        int count = page.getUserCount();
        logger.info("Starting count: {}", count);

        // ✅ PROPER: Track state changes explicitly
        page.clickRegister();
        page.waitForUserCountChange(count);
        count = page.getUserCount();
        assertThat(count).isEqualTo(1);

        page.clickRegister();
        page.waitForUserCountChange(count);
        count = page.getUserCount();
        assertThat(count).isEqualTo(2);

        page.clickClearUsers();
        page.waitForLastActionUpdate("cleared");

        assertThat(page.hasEmptyState())
                .as("Should be back to empty state")
                .isTrue();

        logger.info("Multiple operations handled with proper state tracking!");
    }

    @Test(description = "FIXED: LocalStorage cleanup verification")
    public void testCleanupVerificationFixed() {
        logger.info("Starting FIXED cleanup verification test");

        // Set item explicitly
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("window.localStorage.setItem('test-cleanup', 'active');");

        String value = (String) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return window.localStorage.getItem('test-cleanup');");
        assertThat(value).as("localStorage item should be set").isNotNull();

        // Trigger cleanup
        cleanUpEnvironment();

        // Verify it's gone
        String newValue = (String) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return window.localStorage.getItem('test-cleanup');");
        assertThat(newValue).as("localStorage item should be cleared").isNull();

        logger.info("Cleanup verification complete - localStorage cleared");
    }
}
