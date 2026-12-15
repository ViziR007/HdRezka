package com.automationexercise.tests;

import com.automationexercise.pages.ProductListPage;
import com.automationexercise.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Catalogue")
@Feature("Search")
@DisplayName("Product search")
class SearchTest extends BaseTest {

    @ParameterizedTest(name = "Search for \"{0}\"")
    @ValueSource(strings = {"jeans", "saree", "Blue", "Cotton"})
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Every result's name contains the search word")
    void resultsMatchQuery(String query) {
        ProductListPage results = ProductsPage.openPage().search(query);

        assertThat(results.title()).isEqualToIgnoringCase("Searched Products");
        assertThat(results.productNames())
                .as("results for '%s'", query)
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase(query));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Search also finds products by their category, not only by name")
    void searchMatchesCategory() {
        // "Little Girls Mr. Panda Shirt" has no "top" in its name, but sits in "Kids > Tops & Shirts".
        ProductListPage results = ProductsPage.openPage().search("top");

        assertThat(results.productNames()).contains("Blue Top", "Little Girls Mr. Panda Shirt");
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Search ignores letter case")
    void searchIsCaseInsensitive() {
        var lower = ProductsPage.openPage().search("jeans").productNames();
        var upper = ProductsPage.openPage().search("JEANS").productNames();

        assertThat(upper).containsExactlyInAnyOrderElementsOf(lower);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Search finds an exact product by its full name")
    void searchByFullName() {
        ProductListPage results = ProductsPage.openPage().search("Blue Top");

        assertThat(results.productNames()).contains("Blue Top");
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Search for a word no product has shows no results")
    void searchWithNoMatches() {
        ProductListPage results = ProductsPage.openPage().search("zzqqxx");

        assertThat(results.productCount()).isZero();
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @DisplayName("The search box keeps the query after searching")
    void searchBoxKeepsQuery() {
        ProductsPage page = ProductsPage.openPage();
        page.search("jeans");

        assertThat(page.searchInputValue()).isEqualTo("jeans");
        assertThat(page.currentUrl()).contains("search=jeans");
    }
}
