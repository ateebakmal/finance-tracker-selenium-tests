package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

/**
 * Tests 06-10: client-side validation on the sign-up form. None of these reach
 * the database -- they prove the form refuses to send bad input in the first
 * place.
 */
@DisplayName("02 - Sign-up form validation")
class SignupValidationTest extends BaseTest {

    @Test
    @Order(1)
    @DisplayName("TC-06 the sign-up form offers email, password and confirm fields")
    void signupFormHasThreeFields() {
        open("/signup");
        assertTrue(visible(testId("auth-email")).isDisplayed(), "email field missing");
        assertTrue(visible(testId("auth-password")).isDisplayed(), "password field missing");
        assertTrue(visible(testId("auth-confirm")).isDisplayed(), "confirm field missing");
    }

    @Test
    @Order(2)
    @DisplayName("TC-07 a password under 8 characters is rejected with a hint")
    void shortPasswordIsRejected() {
        open("/signup");
        type(testId("auth-email"), "someone@example.com");
        type(testId("auth-password"), "short");

        assertEquals("Password must be at least 8 characters.",
                visible(testId("auth-password-hint")).getText().trim());
        assertFalse(visible(testId("auth-submit")).isEnabled(),
                "a too-short password must block submission");
    }

    @Test
    @Order(3)
    @DisplayName("TC-08 a confirm field that does not match is rejected with a hint")
    void mismatchedConfirmIsRejected() {
        open("/signup");
        type(testId("auth-email"), "someone@example.com");
        type(testId("auth-password"), PASSWORD);
        type(testId("auth-confirm"), PASSWORD + "-different");

        assertEquals("Passwords do not match.",
                visible(testId("auth-confirm-hint")).getText().trim());
        assertFalse(visible(testId("auth-submit")).isEnabled(),
                "mismatched passwords must block submission");
    }

    @Test
    @Order(4)
    @DisplayName("TC-09 a malformed email address blocks submission")
    void malformedEmailIsRejected() {
        open("/signup");
        type(testId("auth-email"), "not-an-email");
        type(testId("auth-password"), PASSWORD);
        type(testId("auth-confirm"), PASSWORD);

        assertFalse(visible(testId("auth-submit")).isEnabled(),
                "an address with no @ or domain must block submission");
    }

    @Test
    @Order(5)
    @DisplayName("TC-10 'Sign in' takes an existing user back to the login page")
    void loginLinkNavigatesBack() {
        open("/signup");
        click(testId("link-login"));
        waitForPath("/login");
        assertEquals("Quiet", visible(testId("auth-title")).getText().trim());
    }
}
