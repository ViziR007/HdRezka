package com.automationexercise.components;

import com.automationexercise.data.Brand;
import com.automationexercise.data.Category;
import com.automationexercise.pages.ProductListPage;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

/** Left sidebar with the two filters: "Category" (accordion) and "Brands". */
public class LeftSidebar {

    private final SelenideElement categories = $("#accordian");
    private final SelenideElement brands = $(".brands-name");

    @Step("Filter by category '{category}'")
    public ProductListPage selectCategory(Category category) {
        SelenideElement subCategoryLink = $("#" + category.section() + " a[href='" + category.path() + "']");
        // The sub-categories sit in a collapsed panel: expand the section first.
        categories.$("a[href='#" + category.section() + "']").click();
        subCategoryLink.shouldBe(visible).click();
        return new ProductListPage();
    }

    @Step("Filter by brand '{brand}'")
    public ProductListPage selectBrand(Brand brand) {
        brandLink(brand).click();
        return new ProductListPage();
    }

    /** The number in brackets next to a brand, e.g. "(6)" for Polo. */
    public int productCountShownFor(Brand brand) {
        String count = brandLink(brand).$("span").text().replaceAll("\\D", "");
        return Integer.parseInt(count);
    }

    public boolean isDisplayed() {
        return categories.isDisplayed() && brands.isDisplayed();
    }

    private SelenideElement brandLink(Brand brand) {
        return brands.$("a[href='/brand_products/" + brand.displayName() + "']");
    }
}
