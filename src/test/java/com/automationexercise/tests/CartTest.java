package com.automationexercise.tests;

import com.automationexercise.components.CartModal;
import com.automationexercise.components.ProductCard;
import com.automationexercise.data.Product;
import com.automationexercise.pages.CartPage;
import com.automationexercise.pages.ProductDetailsPage;
import com.automationexercise.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Shopping")
@Feature("Cart")
@DisplayName("Cart")
class CartTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("A product added from the catalogue appears in the cart")
    void addProductFromCatalogue() {
        ProductCard card = ProductsPage.openPage().product(0);
        Product product = card.toProduct();

        CartModal modal = card.addToCart();
        assertThat(modal.title()).isEqualTo("Added!");
        assertThat(modal.message()).isEqualTo("Your product has been added to cart.");

        CartPage cart = modal.viewCart();
        assertThat(cart.productNames()).containsExactly(product.name());
        assertThat(cart.priceOf(product.name())).isEqualTo(product.price());
        assertThat(cart.quantityOf(product.name())).isEqualTo(1);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Two different products both appear in the cart")
    void addTwoProducts() {
        ProductsPage catalogue = ProductsPage.openPage();
        String first = catalogue.product(0).name();
        String second = catalogue.product(1).name();

        catalogue.product(0).addToCart().continueShopping();
        catalogue.product(1).addToCart().continueShopping();
        CartPage cart = catalogue.header().openCart();

        assertThat(cart.productNames()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Quantity chosen on the details page is kept in the cart")
    void quantityFromDetailsPage() {
        ProductDetailsPage details = ProductDetailsPage.openPage(1);
        String name = details.name();

        CartPage cart = details.setQuantity(4).addToCart().viewCart();

        assertThat(cart.quantityOf(name)).isEqualTo(4);
        assertThat(cart.totalOf(name)).isEqualTo("Rs. 2000");
    }
}
