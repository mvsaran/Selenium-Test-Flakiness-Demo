package com.flakiness.tests.flaky;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.NetworkLatencyPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Stabilized Test: Network Latency Scenario
 * 
 * This test was previously flaky but has been stabilized by
 * waiting for actual data to load instead of just matching DOM presence.
 */
@Test(groups = { "flaky", "network" })
public class FlakyNetworkLatencyTest extends BaseTest {

    @Test(description = "STABILIZED: Waits for network completion instead of just DOM")
    public void testUserDataLoadFlaky() {
        logger.info("Starting STABILIZED network latency test");

        navigateToStartPage();
        NetworkLatencyPage page = new NetworkLatencyPage(driver);
        page.navigateToNetworkTab();

        // Use high delay to ensure the test handles it gracefully
        page.setApiDelay(3000);

        // Trigger data load
        page.clickLoadData();

        // ✅ STABILIZED: Wait for actual data to be loaded
        page.waitForUserDataLoaded();

        logger.info("User card data is fully loaded");

        String userName = page.getUserName();
        logger.info("User name retrieved: {}", userName);

        // This will pass consistently now
        assertThat(userName)
                .as("User name should be loaded and correct")
                .isNotEqualTo("Loading...")
                .contains("John");
    }

    @Test(description = "STABILIZED: Accounts for data load time properly")
    public void testMultipleFieldsFlaky() {
        logger.info("Starting STABILIZED multiple fields test");

        navigateToStartPage();
        NetworkLatencyPage page = new NetworkLatencyPage(driver);
        page.navigateToNetworkTab();

        page.setApiDelay(2500);
        page.clickLoadData();

        // ✅ STABILIZED: Use proper wait instead of arbitrary sleep
        page.waitForActualUserData();

        String name = page.getUserName();
        String email = page.getUserEmail();
        String role = page.getUserRole();

        logger.info("Retrieved stable data: name={}, email={}, role={}",
                name, email, role);

        assertThat(name).contains("John");
        assertThat(email).contains("@test.com");
        assertThat(role).contains("Engineer");
    }
}
