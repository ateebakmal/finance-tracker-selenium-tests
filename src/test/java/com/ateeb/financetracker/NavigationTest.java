package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

/**
 * Tests 30-33: the bottom navigation bar reaches every section of the signed-in
 * application.
 */
@DisplayName("06 - In-app navigation")
class NavigationTest extends BaseTest {

    @BeforeAll
    void createAccount() {
        registerAndEnterApp(uniqueName("Nav"));
    }

    @Test
    @Order(1)
    @DisplayName("TC-30 the Analytics tab opens the analytics page")
    void navigateToAnalytics() {
        open("/dashboard");
        click(testId("nav-analytics"));

        waitForPath("/analytics");
        assertTrue(visible(testId("analytics-page")).isDisplayed(),
                "the analytics page should render");
    }

    @Test
    @Order(2)
    @DisplayName("TC-31 the Wallet tab opens the transactions page")
    void navigateToTransactions() {
        open("/dashboard");
        click(testId("nav-wallet"));

        waitForPath("/transactions");
        assertTrue(currentPath().startsWith("/transactions"),
                "expected /transactions but was on " + currentPath());
    }

    @Test
    @Order(3)
    @DisplayName("TC-32 the Profile tab opens the profile page")
    void navigateToProfile() {
        open("/dashboard");
        click(testId("nav-profile"));

        waitForPath("/profile");
        assertEquals("Profile", visible(testId("profile-title")).getText().trim());
    }

    @Test
    @Order(4)
    @DisplayName("TC-33 the centre button opens the add-transaction screen")
    void navigateToAddTransaction() {
        open("/dashboard");
        click(testId("nav-add"));

        waitForPath("/add-transaction");
        assertTrue(currentPath().startsWith("/add-transaction"),
                "expected /add-transaction but was on " + currentPath());
    }
}
