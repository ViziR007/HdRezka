package com.automationexercise.tests;

import com.automationexercise.pages.CartPage;
import com.automationexercise.pages.HomePage;
import com.automationexercise.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Catalogue")
@Feature("Navigation")
@DisplayName("Navigation")
class NavigationTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Home page opens with slider, sidebar filters and products")
    void homePageOpens() {
        HomePage home = HomePage.openPage();

        assertThat(home.isSliderDisplayed()).as("slider is shown").isTrue();
        assertThat(home.sidebar().isDisplayed()).as("category and brand filters are shown").isTrue();
        assertThat(home.title()).isEqualToIgnoringCase("Features Items");
        assertThat(home.productCount()).as("products on the home page").isPositive();
    }

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("'Products' in the header opens the full catalogue")
    void productsLinkOpensCatalogue() {
        ProductsPage products = HomePage.openPage().header().openProducts().shouldBeOpened();

        assertThat(products.currentUrl()).endsWith("/products");
        assertThat(products.title()).isEqualToIgnoringCase("All Products");
        assertThat(products.productCount()).as("products in the catalogue").isPositive();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("'Cart' in the header opens an empty cart for a new visitor")
    void cartLinkOpensEmptyCart() {
        CartPage cart = HomePage.openPage().header().openCart();

        assertThat(cart.currentUrl()).endsWith("/view_cart");
        assertThat(cart.isEmpty()).as("cart is empty").isTrue();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("'Home' in the header returns to the home page")
    void homeLinkReturnsHome() {
        HomePage home = ProductsPage.openPage().header().openHome().shouldBeOpened();

        assertThat(home.currentUrl()).endsWith("/");
    }
}
