package com.automationexercise.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.util.List;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

/** "/view_cart": the table of products in the cart. */
public class CartPage extends BasePage {

    private final ElementsCollection rows = $$("#cart_info_table tbody tr");
    private final SelenideElement emptyCartMessage = $("#empty_cart");

    @Step("Open the cart")
    public static CartPage openPage() {
        open("/view_cart");
        return new CartPage();
    }

    public List<String> productNames() {
        return rows.asDynamicIterable().stream()
                .map(row -> row.$(".cart_description h4").text())
                .toList();
    }

    public int quantityOf(String productName) {
        return Integer.parseInt(row(productName).$(".cart_quantity button").text().trim());
    }

    public String priceOf(String productName) {
        return row(productName).$(".cart_price p").text();
    }

    public String totalOf(String productName) {
        return row(productName).$(".cart_total_price").text();
    }

    public boolean isEmpty() {
        return emptyCartMessage.isDisplayed();
    }

    private SelenideElement row(String productName) {
        return rows.findBy(text(productName));
    }
}
