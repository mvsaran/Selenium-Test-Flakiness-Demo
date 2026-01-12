package com.flakiness.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for Network Latency scenario
 */
public class NetworkLatencyPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By networkTab = By.cssSelector("[data-tab='network']");
    private final By apiDelaySlider = By.id("apiDelay");
    private final By loadDataButton = By.id("loadData");
    private final By userCard = By.id("userCard");
    private final By userName = By.id("userName");
    private final By userEmail = By.id("userEmail");
    private final By userRole = By.id("userRole");
    private final By domStatus = By.id("domStatus");
    private final By networkStatus = By.id("networkStatus");

    public NetworkLatencyPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void navigateToNetworkTab() {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(networkTab));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        // Wait for tab content to be active
        wait.until(ExpectedConditions.attributeContains(By.id("network"), "class", "active"));
    }

    public void setApiDelay(int delayMs) {
        WebElement slider = driver.findElement(apiDelaySlider);
        // Set slider value using JavaScript
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input'));",
                slider, delayMs);
    }

    public void clickLoadData() {
        WebElement button = driver.findElement(loadDataButton);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public WebElement getUserCard() {
        return driver.findElement(userCard);
    }

    public String getUserName() {
        WebElement element = driver.findElement(userName);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public String getUserEmail() {
        WebElement element = driver.findElement(userEmail);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public String getUserRole() {
        WebElement element = driver.findElement(userRole);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public boolean isUserCardVisible() {
        return !driver.findElement(userCard).getAttribute("class").contains("hidden");
    }

    /**
     * FLAKY: Waits only for element presence, not actual data
     */
    public void waitForUserCardPresentFlaky() {
        wait.until(ExpectedConditions.presenceOfElementLocated(userCard));
    }

    /**
     * PROPER: Waits for data-loaded attribute to be true
     */
    public void waitForUserDataLoaded() {
        wait.until(attributeEquals(userName, "data-loaded", "true"));
        wait.until(attributeEquals(userEmail, "data-loaded", "true"));
        wait.until(attributeEquals(userRole, "data-loaded", "true"));
    }

    /**
     * PROPER: Waits for specific text content (not "Loading...")
     */
    public void waitForActualUserData() {
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBe(userName, "Loading...")));
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBe(userEmail, "Loading email...")));
    }

    /**
     * Custom expected condition for attribute equals
     */
    private ExpectedCondition<Boolean> attributeEquals(By locator, String attribute, String value) {
        return driver -> {
            WebElement element = driver.findElement(locator);
            String actualValue = element.getAttribute(attribute);
            return value.equals(actualValue);
        };
    }

    public String getDomStatusText() {
        return driver.findElement(domStatus).getText();
    }

    public String getNetworkStatusText() {
        return driver.findElement(networkStatus).getText();
    }
}
