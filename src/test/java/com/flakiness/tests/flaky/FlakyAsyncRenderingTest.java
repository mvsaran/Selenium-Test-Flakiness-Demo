package com.flakiness.tests.flaky;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.AsyncRenderingPage;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stabilized Test: Async Rendering Scenario
 * 
 * This test was previously flaky but has been stabilized by
 * properly handling element staleness and waiting for re-renders.
 */
@Test(groups = { "flaky", "async" })
public class FlakyAsyncRenderingTest extends BaseTest {

    @Test(description = "STABILIZED: Handles element staleness properly")
    public void testRerenderWithoutStalenessHandling() {
        logger.info("Starting STABILIZED async rendering test");

        navigateToStartPage();
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(1500);

        // Get initial element reference (wait for it to be visible first!)
        WebElement firstItem = page.getFirstItemAfterRerender(null); // Passing null will just wait for
                                                                     // visibility/presence
        String initialText = firstItem.getText();
        logger.info("Initial item text: {}", initialText);

        assertThat(initialText).contains("Item 1");

        // Trigger re-render
        page.clickTriggerRerender();

        // ✅ STABILIZED: instead of sleep, use the proper wait that handles staleness
        WebElement updatedItem = page.getFirstItemAfterRerender(firstItem);
        String updatedText = updatedItem.getText();
        logger.info("Updated item text: {}", updatedText);

        assertThat(updatedText).contains("Item 1");
    }

    @Test(description = "STABILIZED: Waits for render to complete")
    public void testRenderCountFlaky() {
        logger.info("Starting STABILIZED render count test");

        navigateToStartPage();
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(2000);

        int initialCount = page.getRenderCount();
        logger.info("Initial render count: {}", initialCount);

        page.clickTriggerRerender();

        // ✅ STABILIZED: Wait for the expected count
        int expectedCount = initialCount + 1;
        page.waitForRenderCount(expectedCount);

        int newCount = page.getRenderCount();
        logger.info("New render count: {}", newCount);

        assertThat(newCount)
                .as("Render count should increment after stabilization")
                .isEqualTo(expectedCount);
    }

    @Test(description = "STABILIZED: Handles multiple re-renders properly")
    public void testMultipleRerendersFlaky() {
        logger.info("Starting STABILIZED multiple re-renders test");

        navigateToStartPage();
        AsyncRenderingPage page = new AsyncRenderingPage(driver);
        page.navigateToAsyncTab();

        page.setRenderDelay(800);

        // First render
        int initialCount = page.getRenderCount();
        page.clickTriggerRerender();
        page.waitForRenderCount(initialCount + 1);

        // Second render
        page.clickTriggerRerender();
        page.waitForRenderCount(initialCount + 2);

        // Check render count
        int count = page.getRenderCount();
        logger.info("Final render count: {}", count);

        assertThat(count).isEqualTo(initialCount + 2);
    }
}
