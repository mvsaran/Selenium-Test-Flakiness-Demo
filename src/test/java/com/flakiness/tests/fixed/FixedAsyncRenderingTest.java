package com.flakiness.tests.fixed;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.AsyncRenderingPage;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FIXED Test: Async Rendering Scenario
 * 
 * This test demonstrates PROPER handling of element staleness
 * and async rendering in modern JavaScript frameworks.
 * 
 * Best practices:
 * - Use stalenessOf to wait for element replacement
 * - Re-fetch elements after staleness detected
 * - Wait for render ID changes
 */
@Test(groups = { "fixed", "async" })
public class FixedAsyncRenderingTest extends BaseTest {

    @Test(description = "FIXED: Properly handles staleness with re-fetching")
    public void testRerenderWithStalenessHandling() {
        logger.info("Starting FIXED async rendering test");

        navigateToStartPage();
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(1500);

        // Get initial element reference
        WebElement firstItem = page.getFirstItemFlaky();
        String initialText = firstItem.getText().trim();
        if (initialText.isEmpty()) {
            initialText = firstItem.getAttribute("innerText").trim();
        }
        logger.info("Initial item text: {}", initialText);

        assertThat(initialText).contains("Item 1");

        // Trigger re-render
        page.clickTriggerRerender();

        // ✅ PROPER: Wait for staleness and re-fetch
        WebElement newFirstItem = page.getFirstItemAfterRerender(firstItem);

        logger.info("Element re-fetched after staleness detected");

        // ✅ New element reference works perfectly
        String updatedText = newFirstItem.getText();
        logger.info("Updated item text: {}", updatedText);

        assertThat(updatedText)
                .as("Should have updated render number")
                .contains("Item 1")
                .contains("Render");

        logger.info("Test passed reliably with staleness handling!");
    }

    @Test(description = "FIXED: Waits for render ID change")
    public void testRenderIdChangeFixed() {
        logger.info("Starting FIXED render ID test");

        driver.get(BASE_URL);
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(2000);

        String initialRenderId = page.getCurrentRenderId();
        logger.info("Initial render ID: {}", initialRenderId);

        page.clickTriggerRerender();

        // ✅ PROPER: Wait for render ID to actually change
        page.waitForRenderIdChange(initialRenderId);

        String newRenderId = page.getCurrentRenderId();
        logger.info("New render ID: {}", newRenderId);

        assertThat(newRenderId)
                .as("Render ID should have changed")
                .isNotEqualTo(initialRenderId);

        logger.info("Render ID changed successfully!");
    }

    @Test(description = "FIXED: Waits for specific render count")
    public void testRenderCountFixed() {
        logger.info("Starting FIXED render count test");

        navigateToStartPage();
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(1800);

        int initialCount = page.getRenderCount();
        logger.info("Initial render count: {}", initialCount);

        page.clickTriggerRerender();

        // ✅ PROPER: Wait for specific render count
        page.waitForRenderCount(initialCount + 1);

        int newCount = page.getRenderCount();
        logger.info("Render count after trigger: {}", newCount);

        assertThat(newCount)
                .as("Render count should increment")
                .isEqualTo(initialCount + 1);

        logger.info("Test passed with proper wait!");
    }

    @Test(description = "FIXED: Multiple re-renders with proper waits")
    public void testMultipleRerendersFixed() {
        logger.info("Starting FIXED multiple re-renders test");

        driver.get(BASE_URL);
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(800);

        int initialCount = page.getRenderCount();

        // First render
        page.clickTriggerRerender();
        // ✅ PROPER: Wait for first render to complete
        page.waitForRenderCount(initialCount + 1);

        logger.info("First render complete");

        // Second render
        page.clickTriggerRerender();
        // ✅ PROPER: Wait for second render to complete
        page.waitForRenderCount(initialCount + 2);

        logger.info("Second render complete");

        int finalCount = page.getRenderCount();

        assertThat(finalCount)
                .as("Both renders should complete")
                .isEqualTo(initialCount + 2);

        logger.info("Multiple renders handled correctly!");
    }
}
