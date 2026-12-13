package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

/**
 * Tests 11-14: every private route bounces an anonymous visitor to /login.
 */
@DisplayName("03 - Route protection")
class RouteProtectionTest extends BaseTest {

    @BeforeEach
    void signOut() {
        clearSession();
    }

    private void assertRedirectedToLogin(String requestedPath) {
        open(requestedPath);
        waitForPath("/login");
        assertTrue(visible(testId("auth-title")).isDisplayed(),
                requestedPath + " should have redirected an anonymous visitor to the login page");
    }

    @Test
    @Order(1)
    @DisplayName("TC-11 /dashboard redirects an anonymous visitor to /login")
    void dashboardIsProtected() {
        assertRedirectedToLogin("/dashboard");
    }

    @Test
    @Order(2)
    @DisplayName("TC-12 /transactions redirects an anonymous visitor to /login")
    void transactionsIsProtected() {
        assertRedirectedToLogin("/transactions");
    }

    @Test
    @Order(3)
    @DisplayName("TC-13 /profile redirects an anonymous visitor to /login")
    void profileIsProtected() {
        assertRedirectedToLogin("/profile");
    }

    @Test
    @Order(4)
    @DisplayName("TC-14 the site root redirects an anonymous visitor to /login")
    void rootIsProtected() {
        assertRedirectedToLogin("/");
    }
}
