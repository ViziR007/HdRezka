package com.automationexercise.tests;

import com.automationexercise.components.ProductCard;
import com.automationexercise.data.Product;
import com.automationexercise.pages.ProductDetailsPage;
import com.automationexercise.pages.ProductsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Catalogue")
@Feature("Product details")
@DisplayName("Product details")
class ProductDetailsTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("'View Product' opens the details of that product")
    void viewProductOpensDetails() {
        ProductCard firstCard = ProductsPage.openPage().product(0);
        Product expected = firstCard.toProduct();

        ProductDetailsPage details = firstCard.openDetails();

        assertThat(details.currentUrl()).contains("/product_details/");
        assertThat(details.name()).isEqualTo(expected.name());
        assertThat(details.price()).isEqualTo(expected.price());
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Details page shows category, availability, condition and brand")
    void detailsShowAllFields() {
        ProductDetailsPage details = ProductDetailsPage.openPage(1);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(details.name()).isEqualTo("Blue Top");
        softly.assertThat(details.category()).isEqualTo("Women > Tops");
        softly.assertThat(details.price()).isEqualTo("Rs. 500");
        softly.assertThat(details.availability()).isEqualTo("In Stock");
        softly.assertThat(details.condition()).isEqualTo("New");
        softly.assertThat(details.brand()).isEqualTo("Polo");
        softly.assertAll();
    }
}
