package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Tests 15-22: the full account lifecycle, end to end, against the real
 * PostgreSQL database behind the API.
 *
 * These run in order and share one browser: each step is the precondition for
 * the next, exactly as a real user would experience them. The account is created
 * fresh with a random address, so the suite can be re-run against the same
 * database as often as the pipeline fires.
 */
@DisplayName("04 - Account lifecycle (database-backed)")
class AuthenticationFlowTest extends BaseTest {

    private String email;
    private String profileName;

    @Test
    @Order(1)
    @DisplayName("TC-15 registering a new account lands on the profile-setup screen")
    void registerNewAccount() {
        email = uniqueEmail();
        profileName = uniqueName("Home");

        register(email);

        assertTrue(visible(testId("setup-title")).isDisplayed(),
                "a brand-new account has no profile, so setup must be mandatory");
        assertTrue(currentPath().startsWith("/setup"),
                "expected to be on /setup but was on " + currentPath());
    }

    @Test
    @Order(2)
    @DisplayName("TC-16 creating the first profile opens the dashboard")
    void createFirstProfile() {
        createProfile(profileName);

        wait.until(ExpectedConditions.textToBe(testId("profile-switcher"), profileName));
        assertEquals(profileName, visible(testId("profile-switcher")).getText().trim(),
                "the dashboard header should name the profile that was just created");
    }

    @Test
    @Order(3)
    @DisplayName("TC-17 the dashboard shows the balance card for the new profile")
    void dashboardShowsBalanceCard() {
        open("/dashboard");

        assertTrue(visible(testId("hero-card")).isDisplayed(),
                "the balance summary should load from the API");
        assertTrue(visible(testId("hero-income")).getText().contains("Income"),
                "the income panel should be present");
        assertTrue(visible(testId("hero-expense")).getText().contains("Spending"),
                "the spending panel should be present");
    }

    @Test
    @Order(4)
    @DisplayName("TC-18 a profile with no transactions shows the empty state")
    void dashboardShowsEmptyState() {
        open("/dashboard");

        assertEquals("Recent activity", visible(testId("section-title")).getText().trim());
        assertEquals("No transactions yet.", visible(testId("transactions-empty")).getText().trim(),
                "a freshly created profile owns no transactions");
    }

    @Test
    @Order(5)
    @DisplayName("TC-19 the profile page reads the registered address back from the database")
    void profilePageShowsRegisteredEmail() {
        open("/profile");

        wait.until(ExpectedConditions.textToBe(testId("profile-email"), email));
        assertEquals(email, visible(testId("profile-email")).getText().trim(),
                "the address stored at registration should come back from the API");
        assertEquals("managing 1 profile", visible(testId("profile-count")).getText().trim());
    }

    @Test
    @Order(6)
    @DisplayName("TC-20 logging out returns to the login page")
    void logOut() {
        open("/profile");
        click(testId("logout-button"));

        waitForPath("/login");
        assertTrue(visible(testId("auth-title")).isDisplayed(),
                "signing out should land back on the sign-in screen");
    }

    @Test
    @Order(7)
    @DisplayName("TC-21 signing up again with the same address is rejected by the server")
    void duplicateRegistrationIsRejected() {
        open("/signup");
        type(testId("auth-email"), email);
        type(testId("auth-password"), PASSWORD);
        type(testId("auth-confirm"), PASSWORD);
        click(testId("auth-submit"));

        String message = visible(testId("auth-error")).getText().trim();
        assertTrue(message.toLowerCase().contains("already exists"),
                "the unique-email constraint should surface as a readable error, got: " + message);
    }

    @Test
    @Order(8)
    @DisplayName("TC-22 the wrong password is refused with an error message")
    void wrongPasswordIsRefused() {
        logIn(email, "definitely-not-the-password");

        assertEquals("Invalid email or password",
                visible(testId("auth-error")).getText().trim(),
                "a bad password must produce a real 401 from the server");
    }

    @Test
    @Order(9)
    @DisplayName("TC-23 the account survives sign-out and signs back in to its own profile")
    void logBackIn() {
        logIn(email, PASSWORD);

        waitForPath("/dashboard");
        wait.until(ExpectedConditions.textToBe(testId("profile-switcher"), profileName));
        assertEquals(profileName, visible(testId("profile-switcher")).getText().trim(),
                "the profile created earlier should still be attached to this account");
    }
}
