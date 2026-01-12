package com.flakiness.tests.diagnostics;

import com.flakiness.base.BaseTest;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * Diagnostics Test to capture environment metrics and check infra stability
 */
public class InfrastructureDiagnosticsTest extends BaseTest {

    @Test(description = "Diagnostic: Check system and browser performance metrics")
    public void testInfrastructureHealth() {
        logger.info("Starting Infrastructure Health Diagnostics");

        navigateToStartPage();

        // Capture browser performance metrics
        Map<String, Object> performance = (Map<String, Object>) ((JavascriptExecutor) driver)
                .executeScript("return window.performance.timing.toJSON()");

        long loadTime = (long) performance.get("loadEventEnd") - (long) performance.get("navigationStart");
        long domReady = (long) performance.get("domContentLoadedEventEnd") - (long) performance.get("navigationStart");

        logger.info("--- Browser Performance Metrics ---");
        logger.info("Page Load Time: {} ms", loadTime);
        logger.info("DOM Content Loaded: {} ms", domReady);

        // Check for JS Heap size if available (Chrome specific)
        try {
            Map<String, Object> memory = (Map<String, Object>) ((JavascriptExecutor) driver)
                    .executeScript("return window.performance.memory.toJSON()");
            logger.info("Used JS Heap Size: {} bytes", memory.get("usedJSHeapSize"));
            logger.info("Total JS Heap Size: {} bytes", memory.get("totalJSHeapSize"));
        } catch (Exception e) {
            logger.warn("Memory metrics not available: {}", e.getMessage());
        }

        // Diagnostic Check: Round-trip timing
        long start = System.currentTimeMillis();
        ((JavascriptExecutor) driver).executeScript("return true");
        long end = System.currentTimeMillis();
        logger.info("JS Execution Round-trip: {} ms", (end - start));

        // Validation - purely for reporting
        if (loadTime > 5000) {
            logger.warn("Slow Infrastructure detected: Page load > 5s");
        }
        if ((end - start) > 500) {
            logger.warn("High Latency detected: JS round-trip > 500ms");
        }
    }
}
