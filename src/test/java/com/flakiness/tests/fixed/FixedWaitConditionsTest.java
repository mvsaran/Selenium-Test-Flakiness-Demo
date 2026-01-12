package com.flakiness.tests.fixed;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.WaitConditionsPage;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FIXED Test: Wait Conditions Scenario
 * 
 * This test demonstrates PROPER use of ExpectedConditions
 * for different element states.
 * 
 * Best practices:
 * - Use visibilityOf for display checks
 * - Use elementToBeClickable for interactions
 * - Handle staleness with proper waits
 */
@Test(groups = { "fixed", "waits" })
public class FixedWaitConditionsTest extends BaseTest {

    @Test(description = "FIXED: Waits for visibility, not just presence")
    public void testHiddenElementFixed() {
        logger.info("Starting FIXED wait conditions test (visibility)");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickShowHidden();

        // ✅ PROPER: Wait for actual visibility
        page.waitForHiddenElementVisible();

        logger.info("Element is now visible (not just present)");

        // ✅ Element is guaranteed to be displayed
        WebElement button = page.getHiddenButton();

        assertThat(button.isDisplayed())
                .as("Element should be visible")
                .isTrue();

        // ✅ Safe to click now
        button.click();
        logger.info("Button clicked successfully!");
    }

    @Test(description = "FIXED: Waits for clickability, not just visibility")
    public void testCoveredElementFixed() {
        logger.info("Starting FIXED covered element test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickShowOverlay();

        // ✅ PROPER: Wait for element to be clickable (overlay removed)
        page.waitForCoveredButtonClickable();

        // ✅ Additionally wait for data attribute
        page.waitForClickableAttribute();

        logger.info("Element is now clickable (not covered)");

        // ✅ Verify overlay is gone
        assertThat(page.isOverlayHidden())
                .as("Overlay should be hidden")
                .isTrue();

        // ✅ Safe to click
        WebElement button = page.getCoveredButton();
        button.click();

        logger.info("Clicked element successfully!");
    }

    @Test(description = "FIXED: Properly handles stale elements")
    public void testStaleElementFixed() {
        logger.info("Starting FIXED stale element test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        // Get initial element and version
        WebElement staleElement = page.getStaleElement();
        String initialVersion = staleElement.getAttribute("data-version");
        logger.info("Initial version: {}", initialVersion);

        // Trigger element replacement
        page.clickCauseStale();

        // ✅ PROPER: Wait for staleness and get new element
        WebElement newElement = page.waitForStaleElementReplacement(staleElement);

        logger.info("Element replaced, got new reference");

        // ✅ Use new element reference
        String newVersion = newElement.getAttribute("data-version");
        logger.info("New version: {}", newVersion);

        assertThat(newVersion)
                .as("Version should have changed")
                .isNotEqualTo(initialVersion);

        logger.info("Stale element handled correctly!");
    }

    @Test(description = "FIXED: Uses attribute-based wait instead of hardcoded timeout")
    public void testAttributeBasedWaitFixed() {
        logger.info("Starting FIXED attribute-based wait test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        // Get initial version
        String initialVersionText = page.getStaleElementVersion();
        String initialVersionValue = page.getDataVersion();

        page.clickCauseStale();

        // ✅ PROPER: Wait for version attribute to change
        page.waitForVersionChange(initialVersionValue);

        logger.info("Version changed (detected via attribute)");

        String newVersionText = page.getStaleElementVersion();
        String newVersionValue = page.getDataVersion();

        assertThat(newVersionValue)
                .as("Version attribute should be different")
                .isNotEqualTo(initialVersionValue);

        assertThat(newVersionText)
                .as("Version text should be different")
                .isNotEqualTo(initialVersionText);

        logger.info("Attribute-based wait works perfectly!");
    }

    @Test(description = "FIXED: Combined wait strategy")
    public void testCombinedWaitStrategyFixed() {
        logger.info("Starting FIXED combined wait strategy test");

        navigateToStartPage();
        WaitConditionsPage page = new WaitConditionsPage(driver);
        page.navigateToWaitsTab();

        page.clickReset(); // Ensure clean state

        page.clickShowHidden();

        // ✅ PROPER: Chain of waits - visibility then clickability
        page.waitForHiddenElementVisible();

        WebElement element = page.getHiddenElement();

        assertThat(element.isDisplayed())
                .as("Element should be displayed")
                .isTrue();

        // Now element is both visible and ready for interaction
        WebElement button = page.getHiddenButton();
        button.click();

        logger.info("Combined wait strategy executed successfully!");
    }
}
