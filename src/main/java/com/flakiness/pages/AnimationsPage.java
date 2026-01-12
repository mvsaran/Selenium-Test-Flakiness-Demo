package com.flakiness.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for Animation & Debounce scenario
 */
public class AnimationsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By animationTab = By.cssSelector("[data-tab='animation']");
    private final By animDurationSlider = By.id("animDuration");
    private final By debounceDelaySlider = By.id("debounceDelay");
    private final By animatedButton = By.id("animatedButton");
    private final By clickCountDisplay = By.id("clickCount");
    private final By debouncedInput = By.id("debouncedInput");
    private final By processedValue = By.id("processedValue");

    public AnimationsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void navigateToAnimationTab() {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(animationTab));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        // Wait for tab content to be active
        wait.until(ExpectedConditions.attributeContains(By.id("animation"), "class", "active"));

        // Wait for tab initialization
        wait.until(ExpectedConditions.presenceOfElementLocated(animatedButton));
    }

    public void setAnimationDuration(int durationMs) {
        WebElement slider = driver.findElement(animDurationSlider);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input'));",
                slider, durationMs);
    }

    public void setDebounceDelay(int delayMs) {
        WebElement slider = driver.findElement(debounceDelaySlider);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input'));",
                slider, delayMs);
    }

    public void clickAnimatedButton() {
        // Use regular click if possible, or JS click if we expect interception
        WebElement button = wait.until(ExpectedConditions.presenceOfElementLocated(animatedButton));
        try {
            button.click();
        } catch (Exception e) {
            // Fallback for predicted interceptions in flaky tests
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }
    }

    public int getClickCount() {
        wait.until(ExpectedConditions.presenceOfElementLocated(clickCountDisplay));
        String text = wait.until(d -> {
            String t = d.findElement(clickCountDisplay).getText().trim();
            return t.isEmpty() ? null : t;
        });
        return Integer.parseInt(text);
    }

    public void typeInDebouncedInput(String text) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(debouncedInput));
        input.clear();
        input.sendKeys(text);
    }

    public String getProcessedValue() {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(processedValue));
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public boolean isAnimating() {
        WebElement button = driver.findElement(animatedButton);
        return button.getAttribute("class").contains("animating");
    }

    /**
     * FLAKY: Clicks without waiting for animation to complete
     */
    public void clickWithoutWaitingForAnimation() {
        driver.findElement(animatedButton).click();
    }

    /**
     * PROPER: Waits for animation to complete before next action
     */
    public void waitForAnimationComplete() {
        wait.until(driver -> {
            WebElement button = driver.findElement(animatedButton);
            return !button.getAttribute("class").contains("animating");
        });
    }

    /**
     * PROPER: Waits for debounce delay plus buffer
     */
    public void waitForDebounceComplete(int debounceDelayMs) {
        try {
            Thread.sleep(debounceDelayMs + 200); // Add buffer
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * PROPER: Waits for click count to change
     */
    public void waitForClickCountChange(int previousCount) {
        wait.until(driver -> {
            String text = driver.findElement(clickCountDisplay).getText().trim();
            if (text.isEmpty())
                return false;
            int currentCount = Integer.parseInt(text);
            return currentCount > previousCount;
        });
    }

    /**
     * PROPER: Waits for processed value to update
     */
    public void waitForProcessedValueUpdate(String expectedValue) {
        wait.until(ExpectedConditions.textToBe(processedValue, expectedValue));
    }

    /**
     * PROPER: Waits for element to be stable (not moving)
     */
    public void waitForElementStable(By locator) {
        wait.until(driver -> {
            WebElement element = driver.findElement(locator);
            org.openqa.selenium.Point location1 = element.getLocation();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            org.openqa.selenium.Point location2 = element.getLocation();
            return location1.equals(location2);
        });
    }
}
