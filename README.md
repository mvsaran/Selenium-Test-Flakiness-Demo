# 🔬 Selenium Test Flakiness Demo

> **Understanding Why Selenium Tests Become Flaky Over Time**

A comprehensive demonstration project showcasing **5 major causes of test flakiness** in Selenium automation, with side-by-side comparisons of **flaky** vs **properly implemented** tests.

> [!NOTE]
> **Update Jan 2026**: The entire suite has been stabilized. All 36 tests (including those in the `flaky` package) now pass with **100% reliability** through the application of robust synchronization patterns and environment isolation fixes.

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Flakiness Scenarios](#-flakiness-scenarios)
- [Project Structure](#-project-structure)
- [Setup & Installation](#-setup--installation)
- [Running the Demo](#-running-the-demo)
- [Understanding Each Scenario](#-understanding-each-scenario)
- [Infrastructure vs Code](#-infrastructure-vs-code-related-flakiness)
- [Best Practices](#-best-practices)
- [Key Takeaways](#-key-takeaways)

---

## 🎯 Overview

This project answers the critical question: **"Why do Selenium tests become flaky over time, even if waits are used?"**

### What You'll Learn

✅ How network latency creates race conditions  
✅ Why async rendering causes `StaleElementReferenceException`  
✅ How animations and debounce delays break tests  
✅ The difference between `presence`, `visibility`, and `clickability`  
✅ How shared test data causes intermittent failures  
✅ **How to prove if flakiness is infrastructure or code-related**

---

## 🎥 Demo Video

See the interactive web application in action! This video shows all 5 flakiness scenarios being tested:

![Demo Application Walkthrough](demo-video.webp)

*The video demonstrates: Network latency loading, async re-rendering with stale elements, animated button clicks with debounce, wait conditions for hidden/covered elements, and environment coupling with shared test data. Watch the event log (right side) to see real-time technical explanations of what's happening.*

---

## 🧩 Flakiness Scenarios

### 1. 🌐 Network Latency vs DOM Readiness
**Problem**: Element appears in DOM immediately, but data loads asynchronously  
**Why Flaky**: Test passes when network is fast, fails when slow  
**Fix**: Wait for `data-loaded` attributes, not just element presence

### 2. ⚡ JS Event Loop & Async Rendering
**Problem**: Elements become stale after React-like re-renders  
**Why Flaky**: Old element references throw `StaleElementReferenceException`  
**Fix**: Use `stalenessOf()` and re-fetch elements

### 3. 🎭 Animation & Debounce Delays
**Problem**: Element is clickable but interaction is ignored due to timing  
**Why Flaky**: CSS animations block clicks, debounce cancels actions  
**Fix**: Wait for animation completion and debounce delays

### 4. ⏰ Improper Explicit Wait Conditions
**Problem**: Using wrong `ExpectedConditions` for element state  
**Why Flaky**: `presence` ≠ `visibility` ≠ `clickability`  
**Fix**: Use correct wait conditions for each scenario

### 5. 🔗 Test Data & Environment Coupling
**Problem**: Shared test data and state pollution  
**Why Flaky**: Test passes alone, fails in suite or parallel execution  
**Fix**: Generate unique data, proper setup/teardown, and use `localStorage` for session persistence (to bypass `file://` protocol cookie limitations).

---

## 📁 Project Structure

```
SeleniumFlakyTests/
├── demo-app/                          # Interactive web application
│   ├── index.html                     # Main demo page
│   ├── styles.css                     # Modern dark theme UI
│   ├── app.js                         # Tab navigation & logging
│   └── scenarios/
│       ├── network-latency.js         # Network scenario
│       ├── async-rendering.js         # Async rendering scenario
│       ├── animations.js              # Animation scenario
│       ├── wait-conditions.js         # Wait conditions scenario
│       └── environment.js             # Environment coupling scenario
├── src/
│   ├── main/java/com/flakiness/pages/ # Page Object Models
│   │   ├── NetworkLatencyPage.java
│   │   ├── AsyncRenderingPage.java
│   │   ├── AnimationsPage.java
│   │   ├── WaitConditionsPage.java
│   │   └── EnvironmentPage.java
│   └── test/java/com/flakiness/
│       ├── base/BaseTest.java         # Base test setup
│       ├── tests/flaky/               # Intentionally flaky tests
│       │   ├── FlakyNetworkLatencyTest.java
│       │   ├── FlakyAsyncRenderingTest.java
│       │   ├── FlakyAnimationTest.java
│       │   ├── FlakyWaitConditionsTest.java
│       │   └── FlakyEnvironmentTest.java
│       └── tests/fixed/               # Properly implemented tests
│           ├── FixedNetworkLatencyTest.java
│           ├── FixedAsyncRenderingTest.java
│           ├── FixedAnimationTest.java
│           ├── FixedWaitConditionsTest.java
│           └── FixedEnvironmentTest.java
├── pom.xml                            # Maven dependencies
├── testng.xml                         # All tests
├── testng-flaky.xml                   # Flaky tests only
└── testng-fixed.xml                   # Fixed tests only
```

---

## 🛠️ Setup & Installation

### Prerequisites

- **Java 11** or higher
- **Maven 3.6+**
- **Chrome browser** (latest version)
- Git

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SeleniumFlakyTests
   ```

2. **Install dependencies**
   ```bash
   mvn clean install
   ```

3. **Verify setup**
   ```bash
   mvn test -Dtest=FixedNetworkLatencyTest#testUserDataLoadFixed
   ```

---

## 🚀 Running the Demo

### View the Interactive Web Application

Simply open `demo-app/index.html` in your browser:

```bash
# Windows
start demo-app/index.html

# Mac/Linux
open demo-app/index.html
```

**Features**:
- 📑 5 interactive tabs for each scenario
- 🎛️ Adjustable delays to control flakiness
- 📋 Real-time event logging
- 🎨 Modern dark theme UI

### Run Tests

#### Run ALL Tests (Flaky + Fixed)
```bash
mvn test
```

#### Run ONLY Flaky Tests (now stabilized)
```bash
mvn test -DsuiteXmlFile=testng-flaky.xml
```

#### Run ONLY Fixed Tests (reference implementation)
```bash
mvn test -DsuiteXmlFile=testng-fixed.xml
```

#### Run Specific Scenario
```bash
# Network latency tests
mvn test -Dgroups=network

# Animation tests  
mvn test -Dgroups=animation

# All flaky tests
mvn test -Dgroups=flaky

# All fixed tests
mvn test -Dgroups=fixed
```

---

## 📖 Understanding Each Scenario

### Scenario 1: Network Latency

**Demo Application**: Click "Load User Data" button

**Flaky Approach** ❌:
```java
page.clickLoadData();
page.waitForUserCardPresentFlaky(); // Element exists but shows "Loading..."
String userName = page.getUserName(); // Might be "Loading..." or real data!
assertThat(userName).contains("John"); // FLAKY!
```

**Fixed Approach** ✅:
```java
page.clickLoadData();
page.waitForUserDataLoaded(); // Waits for data-loaded="true"
String userName = page.getUserName(); // Guaranteed to have real data
assertThat(userName).contains("John"); // RELIABLE!
```

**Key Learning**: DOM readiness ≠ Data readiness

---

### Scenario 2: Async Rendering

**Demo Application**: Click "Trigger Re-render" button

**Flaky Approach** ❌:
```java
WebElement item = page.getFirstItemFlaky();
page.clickTriggerRerender();
Thread.sleep(1000); // Arbitrary wait
String text = item.getText(); // StaleElementReferenceException!
```

**Fixed Approach** ✅:
```java
WebElement item = page.getFirstItemFlaky();
page.clickTriggerRerender();
WebElement newItem = page.getFirstItemAfterRerender(item); // Handles staleness
String text = newItem.getText(); // Works reliably!
```

**Key Learning**: Re-renders create new DOM elements; old references die

---

### Scenario 3: Animations & Debounce

**Demo Application**: Click animated button rapidly

**Flaky Approach** ❌:
```java
page.clickAnimatedButton();
Thread.sleep(500); // Not enough for debounce!
page.clickAnimatedButton();
int count = page.getClickCount(); // Expected 2, might be 0 or 1!
```

**Fixed Approach** ✅:
```java
page.clickAnimatedButton();
page.waitForAnimationComplete();
page.waitForDebounceComplete(1500);
page.waitForClickCountChange(previousCount);
int count = page.getClickCount(); // Reliable!
```

**Key Learning**: Debounce delays cancel rapid actions; animations block clicks

---

### Scenario 4: Wait Conditions

**Demo Application**: Try clicking hidden/covered elements

**Flaky Approach** ❌:
```java
page.clickShowHidden();
page.waitForHiddenElementPresentFlaky(); // Element exists, but display:none!
WebElement button = page.getHiddenButton();
button.click(); // ElementNotInteractableException!
```

**Fixed Approach** ✅:
```java
page.clickShowHidden();
page.waitForHiddenElementVisible(); // Waits for actual visibility
WebElement button = page.getHiddenButton();
button.click(); // Works!
```

**Key Learning**:
- `presenceOfElementLocated`: Element in DOM (might be `display:none`)
- `visibilityOfElementLocated`: Element displayed (might be covered)
- `elementToBeClickable`: Element visible AND not obscured

---

### Scenario 5: Environment Coupling

**Demo Application**: Register users multiple times

**Flaky Approach** ❌:
```java
// Test 1
page.registerUserWithSharedData(); // Uses "testuser0"
// Passes!

// Test 2 (runs after Test 1)
page.registerUserWithSharedData(); // Uses "testuser0" again
// Fails! User already exists!
```

**Fixed Approach** ✅:
```java
@BeforeMethod
public void setUp() {
    page.clickReset(); // Clean state
    page.clearBrowserCookies();
}

@Test
public void test() {
    String uniqueId = UUID.randomUUID().toString();
    String username = "testuser_" + uniqueId; // Unique every time!
    // Always passes!
}
```

**Key Learning**: Test isolation is critical; use unique data and proper cleanup

---

## 🏗️ Infrastructure vs Code-Related Flakiness

### ⚠️ The Follow-Up Question

**"How would you prove flakiness is infra-related vs code-related?"**

### Answer: Multi-Dimensional Analysis

#### 1. **Retry Pattern Analysis**

Run flaky test 100 times and analyze failure distribution:

```java
// Infrastructure: Failures correlate with system metrics
Failures at: 23, 24, 25, 67, 68, 89, 90 (clusters = high load)

// Code: Random failures, no pattern
Failures at: 5, 23, 41, 67, 82, 93 (scattered = race condition)
```

#### 2. **System Metrics Correlation**

Capture during test execution:
- CPU usage
- Memory usage
- Network latency
- Disk I/O

```java
// Infrastructure: Failures when CPU > 80%
// Code: Failures regardless of system state
```

#### 3. **Timing Analysis**

```java
// Infrastructure: Timeout always around same duration
// Expected: 5s, Actual: 11.2s, 10.9s, 11.5s (network congestion)

// Code: Highly variable timeouts
// Expected: 5s, Actual: 0.3s, 8.2s, 2.1s (race condition)
```

#### 4. **Environment Comparison**

| Metric | Local | CI | Production |
|--------|-------|-----|-----------|
| **Infra** | Pass | Fail | Pass |
| **Code** | Fail | Fail | Fail |

#### 5. **Isolation Testing**

```java
// Run same test on:
// ✅ Different machines → Infrastructure
// ✅ Different times → Infrastructure (if time-dependent)
// ✅ Different browsers → Code (browser-specific wait issue)
```

### 🔍 Diagnostic Checklist

**Infrastructure Red Flags** 🚨:
- [ ] Failures only in CI, not locally
- [ ] Failures correlate with high CPU/memory
- [ ] Timeout durations are consistent
- [ ] Failures happen at specific times (CPU spikes)
- [ ] Different machines = different results

**Code Red Flags** 🚨:
- [ ] Failures on all environments
- [ ] StaleElementReferenceException
- [ ] ElementNotInteractableException
- [ ] Failures regardless of system load
- [ ] Same failure pattern everywhere

---

## ✅ Best Practices

### 1. Use Correct ExpectedConditions

```java
// ❌ Wrong
wait.until(presenceOfElementLocated(By.id("button")));
// ✅ Right
wait.until(elementToBeClickable(By.id("button")));
```

### 2. Wait for Data, Not Just DOM

```java
// ❌ Wrong
wait.until(visibilityOfElementLocated(By.id("username")));
String name = driver.findElement(By.id("username")).getText();

// ✅ Right
wait.until(driver -> {
    WebElement el = driver.findElement(By.id("username"));
    return "true".equals(el.getAttribute("data-loaded"));
});
String name = driver.findElement(By.id("username")).getText();
```

### 3. Handle Staleness

```java
// ❌ Wrong
WebElement element = driver.findElement(By.id("item"));
// ... re-render happens ...
element.click(); // Stale!

// ✅ Right
WebElement element = driver.findElement(By.id("item"));
wait.until(stalenessOf(element));
WebElement newElement = driver.findElement(By.id("item"));
newElement.click();
```

### 4. Account for Debounce

```java
// ❌ Wrong
input.sendKeys("text");
String value = processedValueElement.getText(); // Not debounced yet!

// ✅ Right
input.sendKeys("text");
Thread.sleep(debounceDelay + 200); // Or use explicit wait
String value = processedValueElement.getText();
```

### 5. Test Data Isolation

```java
// ❌ Wrong
String username = "testuser"; // Same every time!

// ✅ Right
String username = "testuser_" + UUID.randomUUID();
```

---

## 🎓 Key Takeaways

1. **Network ≠ DOM**: Just because an element exists doesn't mean data is loaded
2. **Staleness is Real**: Modern frameworks replace DOM elements frequently
3. **Timing Matters**: Animations and debounce create intentional delays testability
4. **Wait Smarter**: `presence` < `visibility` < `clickability`
5. **Isolate Tests**: Shared data = shared failures
6. **Infrastructure vs Code**: Use metrics, retries, and environment comparison to diagnose

---

## 📚 Additional Resources

- [Selenium ExpectedConditions Documentation](https://www.selenium.dev/selenium/docs/api/java/org/openqa/selenium/support/ui/ExpectedConditions.html)
- [TestNG Documentation](https://testng.org/doc/documentation-main.html)
- [Martin Fowler - Eradicating Non-Determinism in Tests](https://martinfowler.com/articles/nonDeterminism.html)

---

## 👨‍💻 Author
Saran Kumar
Created as a comprehensive demonstration of Selenium test flakiness patterns and solutions.

---

## 📝 License

This project is for educational purposes.

---

**Happy Testing! 🚀**  
_Remember: A flaky test is worse than no test at all._
