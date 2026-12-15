package com.automationexercise.tests;

import com.automationexercise.components.ProductCard;
import com.automationexercise.data.Brand;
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
@Feature("Brand filter")
@DisplayName("Brand filter")
class BrandFilterTest extends BaseTest {

    @ParameterizedTest(name = "Brand {0}")
    @EnumSource(Brand.class)
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Brand page shows as many products as the counter in the filter")
    void brandShowsAsManyProductsAsItsCounter(Brand brand) {
        ProductsPage catalogue = ProductsPage.openPage();
        int expectedCount = catalogue.sidebar().productCountShownFor(brand);

        ProductListPage page = catalogue.sidebar().selectBrand(brand);

        assertThat(page.title()).isEqualToIgnoringCase(brand.expectedPageTitle());
        assertThat(page.productCount())
                .as("products on the '%s' page vs the counter (%d) next to the brand", brand, expectedCount)
                .isEqualTo(expectedCount);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Every product on the 'Mast & Harbour' page is of that brand")
    void everyProductBelongsToSelectedBrand() {
        Brand brand = Brand.MAST_AND_HARBOUR;
        ProductListPage page = ProductsPage.openPage().sidebar().selectBrand(brand);
        int count = page.productCount();

        SoftAssertions softly = new SoftAssertions();
        for (int i = 0; i < count; i++) {
            ProductCard card = page.product(i);
            String name = card.name();
            ProductDetailsPage details = card.openDetails();
            softly.assertThat(details.brand()).as("brand of '%s'", name).isEqualTo(brand.displayName());
            back();
        }
        softly.assertAll();
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Brand counters add up to the size of the catalogue")
    void brandCountersAddUpToCatalogue() {
        ProductsPage catalogue = ProductsPage.openPage();

        int sumOfCounters = 0;
        for (Brand brand : Brand.values()) {
            sumOfCounters += catalogue.sidebar().productCountShownFor(brand);
        }

        assertThat(sumOfCounters).as("sum of all brand counters").isEqualTo(catalogue.productCount());
    }
}
