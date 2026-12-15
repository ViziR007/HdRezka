package com.automationexercise.components;

import com.automationexercise.data.Product;
import com.automationexercise.pages.ProductDetailsPage;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** One product tile in a list: picture, price, name, "Add to cart" and "View Product". */
public class ProductCard {

    private final SelenideElement root;

    public ProductCard(SelenideElement root) {
        this.root = root;
    }

    public String name() {
        return root.$(".productinfo p").text();
    }

    public String price() {
        return root.$(".productinfo h2").text();
    }

    public Product toProduct() {
        return new Product(name(), price());
    }

    @Step("Add the product to the cart")
    public CartModal addToCart() {
        // On hover an overlay with its own "Add to cart" button covers the card.
        root.hover();
        root.$(".product-overlay .add-to-cart").shouldBe(visible).click();
        return new CartModal($("#cartModal"));
    }

    @Step("Open the product details")
    public ProductDetailsPage openDetails() {
        root.$("a[href^='/product_details/']").scrollIntoCenter().click();
        return new ProductDetailsPage();
    }
}
