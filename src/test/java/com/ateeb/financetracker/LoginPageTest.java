package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

/**
 * Tests 01-05: the sign-in screen, with no account and no network writes.
 */
@DisplayName("01 - Login page")
class LoginPageTest extends BaseTest {

    @Test
    @Order(1)
    @DisplayName("TC-01 the login page loads and shows the application name")
    void loginPageLoads() {
        open("/login");
        assertEquals("Quiet", visible(testId("auth-title")).getText().trim(),
                "The sign-in screen should greet the user with the app name");
    }

    @Test
    @Order(2)
    @DisplayName("TC-02 the login form offers email and password, but no confirm field")
    void loginFormHasTwoFields() {
        open("/login");
        assertTrue(visible(testId("auth-email")).isDisplayed(), "email field missing");
        assertTrue(visible(testId("auth-password")).isDisplayed(), "password field missing");
        assertFalse(isPresent(testId("auth-confirm")),
                "the confirm-password field belongs to sign-up only");
    }

    @Test
    @Order(3)
    @DisplayName("TC-03 Sign in stays disabled while the form is empty")
    void submitDisabledWhenFormEmpty() {
        open("/login");
        assertFalse(visible(testId("auth-submit")).isEnabled(),
                "an empty form must not be submittable");
    }

    @Test
    @Order(4)
    @DisplayName("TC-04 Sign in becomes enabled once both fields are filled in")
    void submitEnabledWhenFormFilled() {
        open("/login");
        type(testId("auth-email"), "someone@example.com");
        type(testId("auth-password"), PASSWORD);
        WebElement submit = visible(testId("auth-submit"));
        wait.until(d -> submit.isEnabled());
        assertTrue(submit.isEnabled(), "a complete form should be submittable");
    }

    @Test
    @Order(5)
    @DisplayName("TC-05 'Create an account' navigates to the sign-up page")
    void signupLinkNavigates() {
        open("/login");
        click(testId("link-signup"));
        waitForPath("/signup");
        assertEquals("Create account", visible(testId("auth-title")).getText().trim(),
                "the sign-up screen should be showing");
    }
}
