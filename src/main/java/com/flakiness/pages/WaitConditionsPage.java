package com.flakiness.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for Wait Conditions scenario
 */
public class WaitConditionsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By waitsTab = By.cssSelector("[data-tab='waits']");
    private final By showHiddenButton = By.id("showHiddenElement");
    private final By showOverlayButton = By.id("showOverlayElement");
    private final By resetButton = By.id("resetWaitScenario");
    private final By causeStaleButton = By.id("causeStaleElement");

    private final By hiddenElement = By.id("hiddenElement");
    private final By hiddenButton = By.id("hiddenButton");
    private final By coveredButton = By.id("coveredButton");
    private final By overlay = By.id("overlay");
    private final By staleElement = By.cssSelector(".stale-element");

    public WaitConditionsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void navigateToWaitsTab() {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(waitsTab));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        // Wait for tab content to be active
        wait.until(ExpectedConditions.attributeContains(By.id("waits"), "class", "active"));
    }

    public void clickShowHidden() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(showHiddenButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public void clickShowOverlay() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(showOverlayButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public void clickReset() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(resetButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public void clickCauseStale() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(causeStaleButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public WebElement getHiddenElement() {
        return driver.findElement(hiddenElement);
    }

    public WebElement getHiddenButton() {
        return driver.findElement(hiddenButton);
    }

    public WebElement getCoveredButton() {
        return driver.findElement(coveredButton);
    }

    public WebElement getStaleElement() {
        return driver.findElement(staleElement);
    }

    public String getStaleElementVersion() {
        return getStaleElementText();
    }

    public String getStaleElementText() {
        WebElement element = driver.findElement(staleElement);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public String getDataVersion() {
        return driver.findElement(staleElement).getAttribute("data-version");
    }

    /**
     * FLAKY: Only waits for presence (element exists in DOM but may not be visible)
     */
    public void waitForHiddenElementPresentFlaky() {
        wait.until(ExpectedConditions.presenceOfElementLocated(hiddenElement));
    }

    /**
     * PROPER: Waits for visibility (element must be displayed)
     */
    public void waitForHiddenElementVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(hiddenElement));
    }

    /**
     * FLAKY: Only waits for visibility (element visible but may be covered)
     */
    public void waitForCoveredButtonVisibleFlaky() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(coveredButton));
    }

    /**
     * PROPER: Waits for element to be clickable (visible AND enabled AND not
     * obscured)
     */
    public void waitForCoveredButtonClickable() {
        wait.until(ExpectedConditions.elementToBeClickable(coveredButton));
    }

    /**
     * PROPER: Waits for data-clickable attribute
     */
    public void waitForClickableAttribute() {
        wait.until(driver -> {
            WebElement button = driver.findElement(coveredButton);
            String clickable = button.getAttribute("data-clickable");
            return "true".equals(clickable);
        });
    }

    /**
     * PROPER: Waits for staleness and re-fetches element
     */
    public WebElement waitForStaleElementReplacement(WebElement oldElement) {
        wait.until(ExpectedConditions.stalenessOf(oldElement));
        return driver.findElement(staleElement);
    }

    /**
     * PROPER: Waits for version attribute to change
     */
    public void waitForVersionChange(String previousVersionValue) {
        wait.until(driver -> {
            String currentVersion = getDataVersion();
            return !previousVersionValue.equals(currentVersion);
        });
    }

    /**
     * PROPER: Checks if overlay is hiding element
     */
    public boolean isOverlayHidden() {
        WebElement overlayElement = driver.findElement(overlay);
        return overlayElement.getAttribute("class").contains("hidden");
    }
}
