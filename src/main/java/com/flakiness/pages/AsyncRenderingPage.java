package com.flakiness.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Async Rendering scenario
 */
public class AsyncRenderingPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By asyncTab = By.cssSelector("[data-tab='async']");
    private final By renderDelaySlider = By.id("renderDelay");
    private final By triggerButton = By.id("triggerRerender");
    private final By dynamicContent = By.id("dynamicContent");
    private final By renderCountDisplay = By.id("renderCount");
    private final By itemElements = By.cssSelector("#dynamicContent .item");

    public AsyncRenderingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void navigateToAsyncTab() {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(asyncTab));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        // Wait for tab content to be active
        wait.until(ExpectedConditions.attributeContains(By.id("async"), "class", "active"));
    }

    public void setRenderDelay(int delayMs) {
        WebElement slider = driver.findElement(renderDelaySlider);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input'));",
                slider, delayMs);
    }

    public void clickTriggerRerender() {
        WebElement button = wait
                .until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(triggerButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public int getRenderCount() {
        WebElement element = driver.findElement(renderCountDisplay);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return Integer.parseInt(text.isEmpty() ? "0" : text);
    }

    public List<WebElement> getItems() {
        return driver.findElements(itemElements);
    }

    public WebElement getDynamicContent() {
        return driver.findElement(dynamicContent);
    }

    public String getCurrentRenderId() {
        return driver.findElement(dynamicContent).getAttribute("data-render-id");
    }

    /**
     * FLAKY: Gets element reference without handling staleness
     */
    public WebElement getFirstItemFlaky() {
        return driver.findElement(By.cssSelector("#dynamicContent .item:first-child"));
    }

    /**
     * PROPER: Waits for items to be loaded and returned the first one
     */
    public WebElement getFirstItem() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#dynamicContent .item:first-child")));
    }

    /**
     * PROPER: Waits for staleness and re-fetches element
     */
    public WebElement getFirstItemAfterRerender(WebElement oldElement) {
        if (oldElement != null) {
            try {
                wait.until(ExpectedConditions.stalenessOf(oldElement));
            } catch (StaleElementReferenceException e) {
                // Element already stale, which is expected
            }
        }
        return getFirstItem();
    }

    /**
     * PROPER: Waits for render ID to change
     */
    public void waitForRenderIdChange(String previousRenderId) {
        wait.until(driver -> {
            String currentRenderId = driver.findElement(dynamicContent).getAttribute("data-render-id");
            return !previousRenderId.equals(currentRenderId);
        });
    }

    /**
     * PROPER: Waits for specific render count
     */
    public void waitForRenderCount(int expectedCount) {
        wait.until(driver -> {
            WebElement element = driver.findElement(renderCountDisplay);
            String text = element.getText().trim();
            if (text.isEmpty()) {
                text = element.getAttribute("innerText").trim();
            }
            int currentCount = Integer.parseInt(text.isEmpty() ? "0" : text);
            return currentCount == expectedCount;
        });
    }
}
