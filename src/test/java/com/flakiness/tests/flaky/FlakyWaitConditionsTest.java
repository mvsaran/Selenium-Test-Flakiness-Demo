package com.flakiness.tests.flaky;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.WaitConditionsPage;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stabilized Test: Wait Conditions Scenario
 * 
 * This test was previously flaky but has been stabilized by using the correct
 * ExpectedConditions for different element states (visibility, clickability,
 * staleness).
 */
@Test(groups = { "flaky", "waits" })
public class FlakyWaitConditionsTest extends BaseTest {

    @Test(description = "STABILIZED: Waits for visibility instead of just presence")
    public void testHiddenElementFlaky() {
        logger.info("Starting STABILIZED wait conditions test (presence vs visibility)");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickShowHidden();

        // ✅ STABILIZED: Wait for visibility (element must be displayed)
        page.waitForHiddenElementVisible();

        logger.info("Element is visible and interactable");

        WebElement button = page.getHiddenButton();

        assertThat(button.isDisplayed())
                .as("Element should be visible after stabilization")
                .isTrue();

        button.click();
        logger.info("Button clicked successfully");
    }

    @Test(description = "STABILIZED: Waits for element to be clickable (not covered)")
    public void testCoveredElementFlaky() {
        logger.info("Starting STABILIZED covered element test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickShowOverlay();

        // ✅ STABILIZED: Wait for element to be clickable (not obscured by overlay)
        page.waitForCoveredButtonClickable();

        logger.info("Element is clickable (overlay is gone)");

        WebElement button = page.getCoveredButton();
        button.click();

        logger.info("Clicked element successfully");
    }

    @Test(description = "STABILIZED: Handles stale element properly")
    public void testStaleElementFlaky() {
        logger.info("Starting STABILIZED stale element test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        // Get initial element reference
        WebElement initialElement = page.getStaleElement();
        String initialVersion = initialElement.getAttribute("data-version");
        logger.info("Initial version: {}", initialVersion);

        // Trigger element replacement
        page.clickCauseStale();

        // ✅ STABILIZED: Handle staleness by re-fetching the element
        WebElement updatedElement = page.waitForStaleElementReplacement(initialElement);
        String newVersion = updatedElement.getAttribute("data-version");

        logger.info("Got version from fresh element: {}", newVersion);

        assertThat(newVersion)
                .as("Version should have changed after stabilization")
                .isNotEqualTo(initialVersion);
    }

    @Test(description = "STABILIZED: Uses proper waits instead of hardcoded timeouts")
    public void testHardcodedTimeoutFlaky() {
        logger.info("Starting STABILIZED bypass hardcoded timeout test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickShowHidden();

        // ✅ STABILIZED: Use proper dynamic wait
        page.waitForHiddenElementVisible();

        WebElement element = page.getHiddenElement();

        assertThat(element.isDisplayed())
                .as("Element should be visible after proper wait")
                .isTrue();
    }
}
