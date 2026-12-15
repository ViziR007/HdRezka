package com.automationexercise.tests;

import com.automationexercise.components.ProductCard;
import com.automationexercise.data.Category;
import com.automationexercise.pages.ProductDetailsPage;
import com.automationexercise.pages.ProductListPage;
import com.automationexercise.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.codeborne.selenide.Selenide.back;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("Catalogue")
@Feature("Category filter")
@DisplayName("Category filter")
class CategoryFilterTest extends BaseTest {

    @ParameterizedTest(name = "Category {0}")
    @EnumSource(Category.class)
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Each category opens its own page with products")
    void categoryOpensItsPage(Category category) {
        ProductListPage page = ProductsPage.openPage().sidebar().selectCategory(category);

        assertThat(page.currentUrl()).endsWith(category.path());
        assertThat(page.title()).isEqualToIgnoringCase(category.expectedPageTitle());
        assertThat(page.productCount()).as("products in %s", category).isPositive();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Every product in 'Men > Jeans' belongs to that category")
    void everyProductBelongsToSelectedCategory() {
        Category category = Category.MEN_JEANS;
        ProductListPage page = ProductsPage.openPage().sidebar().selectCategory(category);
        int count = page.productCount();

        SoftAssertions softly = new SoftAssertions();
        for (int i = 0; i < count; i++) {
            ProductCard card = page.product(i);
            String name = card.name();
            ProductDetailsPage details = card.openDetails();
            softly.assertThat(details.category()).as("category of '%s'", name)
                    .isEqualTo(category.expectedDetailsCategory());
            back();
        }
        softly.assertAll();
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Switching category replaces the products on the page")
    void switchingCategoryChangesProducts() {
        ProductListPage dresses = ProductsPage.openPage().sidebar().selectCategory(Category.WOMEN_DRESS);
        var dressNames = dresses.productNames();

        ProductListPage jeans = dresses.sidebar().selectCategory(Category.MEN_JEANS);

        assertThat(jeans.title()).isEqualToIgnoringCase(Category.MEN_JEANS.expectedPageTitle());
        assertThat(jeans.productNames()).doesNotContainAnyElementsOf(dressNames);
    }
}
