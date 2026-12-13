package com.ateeb.financetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Tests 24-29: creating records through the UI and reading them back.
 *
 * This is the part of the suite that proves the database server is really doing
 * its job: a category and a tag are written through the API, then found again
 * after a full page reload, which throws away all in-memory React state.
 */
@DisplayName("05 - Categories and tags (database-backed)")
class CategoryAndTagTest extends BaseTest {

    private String categoryName;
    private String tagName;

    @BeforeAll
    void createAccount() {
        registerAndEnterApp(uniqueName("Budget"));
        categoryName = uniqueName("Groceries");
        tagName = uniqueName("weekly");
    }

    @Test
    @Order(1)
    @DisplayName("TC-24 the categories page opens from the profile settings list")
    void openCategoriesPage() {
        open("/profile");
        click(testId("settings-categories"));

        waitForPath("/profile/categories");
        assertEquals("Categories", visible(testId("categories-title")).getText().trim());
        assertTrue(visible(testId("category-section-expense")).isDisplayed(),
                "the Expense section should be listed");
        assertTrue(visible(testId("category-section-income")).isDisplayed(),
                "the Income section should be listed");
    }

    @Test
    @Order(2)
    @DisplayName("TC-25 a new expense category is created and appears in the list")
    void createExpenseCategory() {
        open("/profile/categories");
        click(testId("category-section-expense-new"));

        type(testId("category-name-input"), categoryName);
        click(testId("category-create-submit"));

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                testId("category-section-expense"), categoryName));
        assertTrue(visible(testId("category-section-expense")).getText().contains(categoryName),
                "the new category should be listed under Expense");
    }

    @Test
    @Order(3)
    @DisplayName("TC-26 the new category survives a full page reload")
    void categoryIsPersisted() {
        open("/profile/categories");
        driver.navigate().refresh();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                testId("category-section-expense"), categoryName));
        By item = By.xpath("//*[@data-testid='category-item'][normalize-space()='" + categoryName + "']");
        assertTrue(visible(item).isDisplayed(),
                "after a reload the category can only come from the database");
    }

    @Test
    @Order(4)
    @DisplayName("TC-27 the tags page opens from the profile settings list")
    void openTagsPage() {
        open("/profile");
        click(testId("settings-tags"));

        waitForPath("/profile/tags");
        assertEquals("Tags", visible(testId("tags-title")).getText().trim());
    }

    @Test
    @Order(5)
    @DisplayName("TC-28 a new expense tag is created and appears in the list")
    void createExpenseTag() {
        open("/profile/tags");
        click(testId("tag-section-expense-new"));

        type(testId("tag-name-input"), tagName);
        click(testId("tag-create-submit"));

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                testId("tag-section-expense"), tagName));
        assertTrue(visible(testId("tag-section-expense")).getText().contains(tagName),
                "the new tag should be listed under Expense");
    }

    @Test
    @Order(6)
    @DisplayName("TC-29 the new tag survives a full page reload")
    void tagIsPersisted() {
        open("/profile/tags");
        driver.navigate().refresh();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                testId("tag-section-expense"), tagName));
        By item = By.xpath("//*[@data-testid='tag-item'][contains(normalize-space(),'" + tagName + "')]");
        assertTrue(visible(item).isDisplayed(),
                "after a reload the tag can only come from the database");
    }
}
