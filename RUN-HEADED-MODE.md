# Run Selenium Tests in Headed Mode

This directory contains scripts to run the Selenium tests with visible browser windows (headed mode).

## Quick Start

### Windows
```bash
.\run-headed-tests.bat
```

### Command Line (All Platforms)
```bash
# Run single test
mvn test -Dtest=FixedNetworkLatencyTest#testUserDataLoadFixed

# Run all fixed tests
mvn test -Dgroups=fixed

# Run specific scenario
mvn test -Dtest=FixedAnimationTest
```

## What You'll See

When running in **headed mode** (default configuration):
- ✅ Chrome browser window opens
- ✅ You see the demo application load
- ✅ Elements being interacted with are highlighted
- ✅ You can watch waits in action
- ✅ Browser closes after test completes

## Configuration

The tests are configured for headed mode in `BaseTest.java`:
```java
ChromeOptions options = new ChromeOptions();
options.addArguments("--start-maximized");
// NO headless argument = headed mode!
```

## Headless Mode (Optional)

To run tests in headless mode (no visible browser), add to `BaseTest.java`:
```java
options.addArguments("--headless=new");
```

## Recommended Tests to Watch

1. **Network Latency** - See data loading delays
   ```bash
   mvn test -Dtest=FixedNetworkLatencyTest
   ```

2. **Async Rendering** - Watch elements re-render
   ```bash
   mvn test -Dtest=FixedAsyncRenderingTest
   ```

3. **Animations** - See animated button interactions
   ```bash
   mvn test -Dtest=FixedAnimationTest
   ```

4. **Wait Conditions** - Watch elements appear/hide
   ```bash
   mvn test -Dtest=FixedWaitConditionsTest
   ```

5. **Environment** - See user registration flow
   ```bash
   mvn test -Dtest=FixedEnvironmentTest
   ```

## Slow Down Execution (For Better Visibility)

To slow down test execution for demonstration purposes, you can:

1. Increase wait times in `BaseTest.java`:
   ```java
   wait = new WebDriverWait(driver, Duration.ofSeconds(20));
   ```

2. Add highlights to elements (in Page Objects):
   ```java
   ((JavascriptExecutor) driver).executeScript(
       "arguments[0].style.border='3px solid red'", element);
   ```

3. Add sleep for demonstration:
   ```java
   Thread.sleep(2000); // Pause for 2 seconds
   ```

## Troubleshooting

**Browser closes too fast?**
- Add `Thread.sleep(5000);` before `driver.quit()` in `BaseTest.tearDown()`

**Want to keep browser open after test?**
- Comment out `driver.quit()` in `BaseTest.tearDown()` (for debugging only)

**Chrome not found?**
- WebDriverManager will automatically download ChromeDriver
- Ensure Chrome browser is installed

## Test Execution Tips

- Run one test at a time for better visibility
- Use `--start-maximized` to see full page
- Check console logs for detailed test steps
- Review `test-logs/selenium-flakiness.log` for complete logs
