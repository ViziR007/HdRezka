package com.automationexercise.components;

import com.automationexercise.pages.CartPage;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.visible;

/** The "Added!" pop-up shown after a product is added to the cart. */
public class CartModal {

    private final SelenideElement root;

    public CartModal(SelenideElement root) {
        this.root = root.shouldBe(visible);
    }

    public String title() {
        return root.$(".modal-title").text();
    }

    public String message() {
        return root.$(".modal-body p").text();
    }

    @Step("Click 'Continue Shopping'")
    public void continueShopping() {
        root.$("button.close-modal").click();
        root.shouldBe(hidden);
    }

    @Step("Click 'View Cart'")
    public CartPage viewCart() {
        root.$("a[href='/view_cart']").click();
        return new CartPage();
    }
}
