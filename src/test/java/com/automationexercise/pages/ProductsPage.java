package com.automationexercise.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

/** The "/products" page: the full catalogue with a search box on top. */
public class ProductsPage extends ProductListPage {

    private final SelenideElement searchInput = $("#search_product");
    private final SelenideElement searchButton = $("#submit_search");
    private final SelenideElement title = $(".features_items h2.title");

    @Step("Open the products page")
    public static ProductsPage openPage() {
        open("/products");
        return new ProductsPage().shouldBeOpened();
    }

    public ProductsPage shouldBeOpened() {
        title.shouldHave(text("All Products"));
        return this;
    }

    @Step("Search for '{query}'")
    public ProductListPage search(String query) {
        searchInput.setValue(query);
        searchButton.click();
        title.shouldHave(text("Searched Products"));
        return new ProductListPage();
    }

    public String searchInputValue() {
        return searchInput.getValue();
    }
}
