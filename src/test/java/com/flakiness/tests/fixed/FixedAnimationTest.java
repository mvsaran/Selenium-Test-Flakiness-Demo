package com.flakiness.tests.fixed;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.AnimationsPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FIXED Test: Animations & Debounce Scenario
 * 
 * This test demonstrates PROPER handling of CSS animations
 * and debounce delays in user interactions.
 * 
 * Best practices:
 * - Wait for animation completion
 * - Account for debounce delays
 * - Verify element stability before interaction
 */
@Test(groups = { "fixed", "animation" })
public class FixedAnimationTest extends BaseTest {

    @Test(description = "FIXED: Waits for animation and debounce completion")
    public void testAnimatedButtonClickFixed() {
        logger.info("Starting FIXED animation test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int animDuration = 2000;
        int debounceDelay = 1500;

        page.setAnimationDuration(animDuration);
        page.setDebounceDelay(debounceDelay);

        int initialCount = page.getClickCount();
        logger.info("Initial click count: {}", initialCount);

        // First click
        page.clickAnimatedButton();

        // ✅ PROPER: Wait for animation to complete
        page.waitForAnimationComplete();
        logger.info("First animation complete");

        // ✅ PROPER: Wait for debounce delay
        page.waitForDebounceComplete(debounceDelay);
        logger.info("First debounce complete");

        // ✅ PROPER: Wait for count to actually update
        page.waitForClickCountChange(initialCount);

        int countAfterFirst = page.getClickCount();
        logger.info("Count after first click: {}", countAfterFirst);

        // Second click (now safe to click again)
        page.clickAnimatedButton();

        // ✅ PROPER: Wait again for animation and debounce
        page.waitForAnimationComplete();
        page.waitForDebounceComplete(debounceDelay);
        page.waitForClickCountChange(countAfterFirst);

        int finalCount = page.getClickCount();
        logger.info("Final click count: {}", finalCount);

        assertThat(finalCount)
                .as("Both clicks should be registered")
                .isEqualTo(initialCount + 2);

        logger.info("Test passed with proper animation/debounce handling!");
    }

    @Test(description = "FIXED: Waits for debounced input processing")
    public void testDebouncedInputFixed() {
        logger.info("Starting FIXED debounced input test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int debounceDelay = 2000;
        page.setDebounceDelay(debounceDelay);

        String testValue = "FixedTest";
        page.typeInDebouncedInput(testValue);

        logger.info("Typed value: {}", testValue);

        // ✅ PROPER: Wait for processed value to update
        page.waitForProcessedValueUpdate(testValue);

        String processedValue = page.getProcessedValue();
        logger.info("Processed value: {}", processedValue);

        assertThat(processedValue)
                .as("Processed value should match input after debounce")
                .isEqualTo(testValue);

        logger.info("Debounced input handled correctly!");
    }

    @Test(description = "FIXED: Single click with proper wait for count change")
    public void testSingleClickWithDebounceFixed() {
        logger.info("Starting FIXED single click test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int debounceDelay = 1200;
        page.setAnimationDuration(1000);
        page.setDebounceDelay(debounceDelay);

        int initialCount = page.getClickCount();

        // Click once
        page.clickAnimatedButton();

        // ✅ PROPER: Wait for both animation and debounce
        page.waitForAnimationComplete();
        page.waitForDebounceComplete(debounceDelay);

        // ✅ PROPER: Verify count changed
        page.waitForClickCountChange(initialCount);

        int finalCount = page.getClickCount();

        assertThat(finalCount)
                .as("Click should be registered after debounce")
                .isEqualTo(initialCount + 1);

        logger.info("Single click with debounce handled perfectly!");
    }

    @Test(description = "FIXED: Multiple inputs with debounce handling")
    public void testMultipleInputsFixed() {
        logger.info("Starting FIXED multiple inputs test");

        navigateToStartPage();
        AnimationsPage page = new AnimationsPage(driver);
        page.navigateToAnimationTab();

        int debounceDelay = 1500;
        page.setDebounceDelay(debounceDelay);

        // First input
        String value1 = "First";
        page.typeInDebouncedInput(value1);
        page.waitForProcessedValueUpdate(value1);
        logger.info("First value processed: {}", value1);

        // Second input (completely new value)
        String value2 = "Second";
        page.typeInDebouncedInput(value2);
        page.waitForProcessedValueUpdate(value2);
        logger.info("Second value processed: {}", value2);

        String finalValue = page.getProcessedValue();

        assertThat(finalValue)
                .as("Should have latest processed value")
                .isEqualTo(value2);

        logger.info("Multiple debounced inputs handled correctly!");
    }
}
