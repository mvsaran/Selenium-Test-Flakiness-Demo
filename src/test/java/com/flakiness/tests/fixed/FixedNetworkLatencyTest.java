package com.flakiness.tests.fixed;

import com.flakiness.base.BaseTest;
import com.flakiness.pages.NetworkLatencyPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * FIXED Test: Network Latency Scenario
 * 
 * This test demonstrates PROPER handling of network latency
 * by waiting for actual data availability, not just DOM presence.
 * 
 * Best practices:
 * - Wait for data-loaded attributes
 * - Validate actual content, not "Loading..." text
 * - Use custom ExpectedConditions for API completion
 */
@Test(groups = { "fixed", "network" })
public class FixedNetworkLatencyTest extends BaseTest {

        @Test(description = "FIXED: Waits for data-loaded attribute")
        public void testUserDataLoadFixed() {
                logger.info("Starting FIXED network latency test");

                navigateToStartPage();
                NetworkLatencyPage page = new NetworkLatencyPage(driver);
                page.navigateToNetworkTab();

                // Set a longer delay - our proper waits will handle it!
                page.setApiDelay(3000);

                // Trigger data load
                page.clickLoadData();

                // ✅ PROPER: Wait for data-loaded attribute to be true
                page.waitForUserDataLoaded();

                logger.info("User data is fully loaded (verified by data-loaded attribute)");

                // ✅ Now we can safely assert - data is guaranteed to be there
                String userName = page.getUserName();
                logger.info("User name: {}", userName);

                assertThat(userName)
                                .as("User name should be loaded correctly")
                                .isNotEqualTo("Loading...")
                                .contains("John");

                logger.info("Test passed reliably!");
        }

        @Test(description = "FIXED: Validates actual content not 'Loading...'")
        public void testMultipleFieldsFixed() {
                logger.info("Starting FIXED multiple fields test");

                navigateToStartPage();
                NetworkLatencyPage page = new NetworkLatencyPage(driver);
                page.navigateToNetworkTab();

                page.setApiDelay(2500);
                page.clickLoadData();

                // ✅ PROPER: Wait for actual data (not "Loading..." text)
                page.waitForActualUserData();

                logger.info("All fields loaded with actual data");

                // ✅ All fields are guaranteed to have real data now
                String name = page.getUserName();
                String email = page.getUserEmail();
                String role = page.getUserRole();

                logger.info("Retrieved data: name={}, email={}, role={}", name, email, role);

                assertThat(name)
                                .as("User name should be loaded")
                                .contains("John");

                assertThat(email)
                                .as("Email should be loaded")
                                .contains("@test.com");

                assertThat(role)
                                .as("Role should be loaded")
                                .contains("Engineer");

                logger.info("All assertions passed!");
        }

        @Test(description = "FIXED: Validates network status indicators")
        public void testNetworkStatusFixed() {
                logger.info("Starting FIXED network status test");

                navigateToStartPage();
                NetworkLatencyPage page = new NetworkLatencyPage(driver);
                page.navigateToNetworkTab();

                page.setApiDelay(2000);
                page.clickLoadData();

                // ✅ PROPER: Wait for both DOM and Network completion
                page.waitForUserDataLoaded();

                // Verify status indicators
                String domStatus = page.getDomStatusText();
                String networkStatus = page.getNetworkStatusText();

                logger.info("DOM Status: {}, Network Status: {}", domStatus, networkStatus);

                assertThat(domStatus)
                                .as("DOM should be ready")
                                .contains("DOM Ready");

                assertThat(networkStatus)
                                .as("Network should be complete")
                                .contains("Network Complete");

                logger.info("Both DOM and Network are confirmed complete!");
        }
}
