package com.ateeb.financetracker;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared Selenium plumbing for every test class.
 *
 * One headless Chrome per test CLASS (not per test method): starting a browser
 * costs about a second, and the ordered flows inside a class deliberately build
 * on each other (register -> create profile -> use the app). Each class gets a
 * fresh browser and, where it needs one, a freshly registered account, so the
 * classes stay independent of each other and of the order Surefire runs them in.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class BaseTest {

    /** Password used by every account the suite creates. Meets the 8-char rule. */
    protected static final String PASSWORD = "Selenium#2026";

    protected static final String BASE_URL = resolveBaseUrl();

    protected WebDriver driver;
    protected WebDriverWait wait;

    /**
     * Where the application under test lives.
     *
     * Resolution order: -Dapp.url, then the APP_URL environment variable, then a
     * local default. The Jenkins pipeline passes the Compose service name, so the
     * suite never needs to know the EC2 instance's public IP.
     */
    private static String resolveBaseUrl() {
        String url = System.getProperty("app.url");
        if (isBlank(url)) {
            url = System.getenv("APP_URL");
        }
        if (isBlank(url)) {
            url = "http://localhost:3000";
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @BeforeAll
    void startBrowser() {
        // The container already ships ChromeDriver. Pointing at it explicitly
        // stops Selenium Manager from downloading a second copy.
        //
        // Only honoured when the file is really there: a stale or wrong path in
        // CHROMEDRIVER would otherwise abort every test with NoSuchDriverException
        // instead of falling back to the driver the image does provide.
        String driverPath = System.getenv("CHROMEDRIVER");
        if (!isBlank(driverPath) && Files.isExecutable(Paths.get(driverPath))) {
            System.setProperty("webdriver.chrome.driver", driverPath);
            System.out.println("[selenium] using ChromeDriver at " + driverPath);
        } else if (!isBlank(driverPath)) {
            System.out.println("[selenium] CHROMEDRIVER=" + driverPath
                    + " is not an executable file; letting Selenium Manager find the driver");
        }

        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--headless=new",
                // Required: the test container runs as root, so Chrome's sandbox
                // cannot drop privileges and would refuse to start without this.
                "--no-sandbox",
                // Docker gives /dev/shm only 64 MB by default; Chrome crashes on
                // bigger pages unless it is told to use /tmp instead.
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1280,1000",
                "--remote-allow-origins=*",
                "--disable-extensions",
                "--disable-search-engine-choice-screen",
                "--lang=en-US");

        String binary = System.getenv("CHROME_BIN");
        if (!isBlank(binary)) {
            options.setBinary(binary);
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        System.out.println("[selenium] application under test: " + BASE_URL);
    }

    @AfterAll
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /* ----------------------------------------------------------------
       Locators and small helpers
       ---------------------------------------------------------------- */

    /**
     * Every element the suite touches is tagged with data-testid in the React
     * source. Class names are Tailwind utilities that change whenever the design
     * changes; a test id is a contract, so the tests do not break on a restyle.
     */
    protected static By testId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    protected void open(String path) {
        driver.get(BASE_URL + path);
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    protected void click(By by) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(by));
        try {
            element.click();
        } catch (ElementClickInterceptedException interceptedByToast) {
            // sonner toasts briefly cover the bottom of the viewport.
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    /**
     * Replaces a React-controlled input's value.
     *
     * WebElement.clear() does not always produce the input event React listens
     * for, which leaves component state holding the old text while the DOM shows
     * none. Select-all followed by typing goes through the real key pipeline.
     */
    protected void type(By by, String text) {
        WebElement element = visible(by);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        element.sendKeys(text);
    }

    protected void waitForPath(String path) {
        wait.until(ExpectedConditions.urlContains(path));
    }

    protected String currentPath() {
        return driver.getCurrentUrl().replace(BASE_URL, "");
    }

    protected String uniqueEmail() {
        return "selenium." + UUID.randomUUID().toString().substring(0, 12) + "@example.com";
    }

    protected String uniqueName(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    /** Drops the access token and the refresh cookie, leaving the browser signed out. */
    protected void clearSession() {
        open("/login");
        ((JavascriptExecutor) driver)
                .executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
        open("/login");
    }

    /* ----------------------------------------------------------------
       Reusable application flows
       ---------------------------------------------------------------- */

    /** Registers a brand-new account and stops on the mandatory profile-setup screen. */
    protected void register(String email) {
        open("/signup");
        type(testId("auth-email"), email);
        type(testId("auth-password"), PASSWORD);
        type(testId("auth-confirm"), PASSWORD);
        click(testId("auth-submit"));
        waitForPath("/setup");
    }

    /** Completes the setup screen, which lands the browser on the dashboard. */
    protected void createProfile(String name) {
        type(testId("setup-name"), name);
        click(testId("setup-continue"));
        waitForPath("/dashboard");
    }

    protected void logIn(String email, String password) {
        open("/login");
        type(testId("auth-email"), email);
        type(testId("auth-password"), password);
        click(testId("auth-submit"));
    }

    /** Register + create a profile: the shortest path to a usable signed-in app. */
    protected String registerAndEnterApp(String profileName) {
        String email = uniqueEmail();
        register(email);
        createProfile(profileName);
        return email;
    }
}
