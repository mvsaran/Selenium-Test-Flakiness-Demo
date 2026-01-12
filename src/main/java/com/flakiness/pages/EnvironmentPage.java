package com.flakiness.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Environment Coupling scenario
 */
public class EnvironmentPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By environmentTab = By.cssSelector("[data-tab='environment']");
    private final By registerButton = By.id("registerUser");
    private final By clearButton = By.id("clearUsers");
    private final By resetButton = By.id("resetEnvironment");

    private final By userListItems = By.cssSelector("#userList li:not(.empty-state)");
    private final By sessionIdDisplay = By.id("sessionId");
    private final By lastActionDisplay = By.id("lastAction");
    private final By cookieStatusDisplay = By.id("cookieStatus");

    public EnvironmentPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void navigateToEnvironmentTab() {
        WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(environmentTab));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
        // Wait for tab content to be active
        wait.until(ExpectedConditions.attributeContains(By.id("environment"), "class", "active"));
    }

    public void clickRegister() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(registerButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public void clickClearUsers() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(clearButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public void clickReset() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(resetButton));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    public int getUserCount() {
        List<WebElement> users = driver.findElements(userListItems);
        return users.size();
    }

    public List<WebElement> getUsers() {
        return driver.findElements(userListItems);
    }

    public String getSessionId() {
        WebElement element = driver.findElement(sessionIdDisplay);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public String getLastAction() {
        WebElement element = driver.findElement(lastActionDisplay);
        String text = element.getText().trim();
        if (text.isEmpty()) {
            text = element.getAttribute("innerText").trim();
        }
        return text;
    }

    public String getCookieStatus() {
        return driver.findElement(cookieStatusDisplay).getText();
    }

    public boolean hasEmptyState() {
        List<WebElement> emptyStates = driver.findElements(By.cssSelector("#userList .empty-state"));
        return !emptyStates.isEmpty();
    }

    /**
     * FLAKY: Uses shared/predictable test data
     */
    public void registerUserWithSharedData() {
        // This will use the app's internal counter which causes conflicts
        clickRegister();
    }

    /**
     * PROPER: Validates user was actually registered
     */
    public void waitForUserCountChange(int previousCount) {
        wait.until(driver -> {
            List<WebElement> users = driver.findElements(userListItems);
            return users.size() != previousCount;
        });
    }

    /**
     * PROPER: Waits for last action to update
     */
    public void waitForLastActionUpdate(String expectedAction) {
        wait.until(driver -> {
            WebElement element = driver.findElement(lastActionDisplay);
            String text = element.getText().trim();
            if (text.isEmpty()) {
                text = element.getAttribute("innerText").trim();
            }
            return text.contains(expectedAction);
        });
    }

    /**
     * PROPER: Waits for session ID to be populated
     */
    public void waitForSessionIdReady() {
        wait.until(driver -> {
            String sid = getSessionId();
            return sid != null && !sid.isEmpty() && !sid.equals("none");
        });
    }

    /**
     * PROPER: Waits for session ID to change
     */
    public void waitForSessionIdChange(String previousSessionId) {
        wait.until(driver -> {
            String currentSessionId = getSessionId();
            return !previousSessionId.equals(currentSessionId);
        });
    }

    /**
     * PROPER: Clears browser cookies
     */
    public void clearBrowserCookies() {
        driver.manage().deleteAllCookies();
    }

    /**
     * PROPER: Clears local storage
     */
    public void clearLocalStorage() {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "window.localStorage.clear();");
    }

    /**
     * Get cookie value
     */
    public String getCookieValue(String cookieName) {
        Cookie cookie = driver.manage().getCookieNamed(cookieName);
        return cookie != null ? cookie.getValue() : null;
    }
}
