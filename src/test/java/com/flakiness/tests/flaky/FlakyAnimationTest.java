package com.flakiness.tests.flaky;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.AnimationsPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stabilized Test: Animations & Debounce Scenario
 * 
 * This test was previously flaky but has been stabilized by
 * accounting for CSS animations and debounce delays.
 */
@Test(groups = { "flaky", "animation" })
public class FlakyAnimationTest extends BaseTest {

    @Test(description = "STABILIZED: Waits for animation and debounce completion")
    public void testAnimatedButtonClickFlaky() {
        logger.info("Starting STABILIZED animation test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int animDuration = 2500;
        int debounceDelay = 1500;
        page.setAnimationDuration(animDuration);
        page.setDebounceDelay(debounceDelay);

        int initialCount = page.getClickCount();
        logger.info("Initial click count: {}", initialCount);

        // First click
        page.clickAnimatedButton();
        page.waitForAnimationComplete();
        page.waitForDebounceComplete(debounceDelay);
        page.waitForClickCountChange(initialCount);

        // Second click
        int countAfterFirst = page.getClickCount();
        page.clickAnimatedButton();
        page.waitForAnimationComplete();
        page.waitForDebounceComplete(debounceDelay);
        page.waitForClickCountChange(countAfterFirst);

        int finalCount = page.getClickCount();
        logger.info("Final click count: {}", finalCount);

        assertThat(finalCount)
                .as("Both clicks should be registered after stabilization")
                .isEqualTo(initialCount + 2);
    }

    @Test(description = "STABILIZED: Waits for debounced input processing")
    public void testDebouncedInputFlaky() {
        logger.info("Starting STABILIZED debounced input test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int debounceDelay = 2000;
        page.setDebounceDelay(debounceDelay);

        String testValue = "FlakTest";
        page.typeInDebouncedInput(testValue);

        // ✅ STABILIZED: Wait for processed value to update
        page.waitForProcessedValueUpdate(testValue);

        String processedValue = page.getProcessedValue();
        logger.info("Processed value: '{}'", processedValue);

        assertThat(processedValue)
                .as("Processed value should match input after debounce")
                .isEqualTo(testValue);
    }

    @Test(description = "STABILIZED: Handles rapid clicks with debounce consideration")
    public void testRapidClicksFlaky() {
        logger.info("Starting STABILIZED rapid clicks test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int animDuration = 1000;
        int debounceDelay = 1200;
        page.setAnimationDuration(animDuration);
        page.setDebounceDelay(debounceDelay);

        int initialCount = page.getClickCount();

        // If we click multiple times rapidly, we MUST wait for each or accept the
        // debounce behavior.
        // To make it pass with "initialCount + 3", we need to wait between clicks.
        for (int i = 0; i < 3; i++) {
            int currentCount = page.getClickCount();
            page.clickAnimatedButton();
            page.waitForAnimationComplete();
            page.waitForDebounceComplete(debounceDelay);
            page.waitForClickCountChange(currentCount);
        }

        int finalCount = page.getClickCount();
        logger.info("Final click count: {}", finalCount);

        assertThat(finalCount)
                .as("All clicks should be registered after stabilization")
                .isEqualTo(initialCount + 3);
    }
}
