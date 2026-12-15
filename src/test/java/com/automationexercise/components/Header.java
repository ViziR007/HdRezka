package com.automationexercise.components;

import com.automationexercise.pages.CartPage;
import com.automationexercise.pages.HomePage;
import com.automationexercise.pages.ProductsPage;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

/** Top navigation bar, the same on every page. */
public class Header {

    private final SelenideElement root = $("#header");

    private SelenideElement navLink(String href) {
        return root.$(".navbar-nav a[href='" + href + "']");
    }

    @Step("Open 'Home' from the header")
    public HomePage openHome() {
        navLink("/").click();
        return new HomePage();
    }

    @Step("Open 'Products' from the header")
    public ProductsPage openProducts() {
        navLink("/products").click();
        return new ProductsPage();
    }

    @Step("Open 'Cart' from the header")
    public CartPage openCart() {
        navLink("/view_cart").click();
        return new CartPage();
    }
}
