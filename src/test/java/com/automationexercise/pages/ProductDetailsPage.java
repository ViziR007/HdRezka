package com.automationexercise.pages;

import com.automationexercise.components.CartModal;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/** "/product_details/{id}": name, category, price, availability, condition, brand. */
public class ProductDetailsPage extends BasePage {

    private final SelenideElement info = $(".product-information");

    @Step("Open the details of product #{id}")
    public static ProductDetailsPage openPage(int id) {
        open("/product_details/" + id);
        return new ProductDetailsPage();
    }

    public ProductDetailsPage() {
        info.shouldBe(visible);
    }

    public String name() {
        return info.$("h2").text();
    }

    /** E.g. "Women > Tops" (without the "Category:" label). */
    public String category() {
        return info.$x("./p[starts-with(normalize-space(), 'Category:')]").text()
                .replace("Category:", "").trim();
    }

    public String price() {
        return info.$("span > span").text();
    }

    public String availability() {
        return labelledValue("Availability");
    }

    public String condition() {
        return labelledValue("Condition");
    }

    public String brand() {
        return labelledValue("Brand");
    }

    @Step("Set quantity to {quantity}")
    public ProductDetailsPage setQuantity(int quantity) {
        info.$("#quantity").setValue(String.valueOf(quantity));
        return this;
    }

    @Step("Click 'Add to cart'")
    public CartModal addToCart() {
        info.$("button.cart").click();
        return new CartModal($("#cartModal"));
    }

    /** Reads "<p><b>Brand:</b> Polo</p>" as "Polo". */
    private String labelledValue(String label) {
        return info.$x("./p[b[normalize-space()='" + label + ":']]").text()
                .replace(label + ":", "").trim();
    }
}
