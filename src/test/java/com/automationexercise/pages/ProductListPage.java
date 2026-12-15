package com.automationexercise.pages;

import com.automationexercise.components.ProductCard;
import com.automationexercise.data.Product;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.List;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * Any page that shows a grid of products under a heading: all products,
 * a category, a brand or search results.
 */
public class ProductListPage extends BasePage {

    private final SelenideElement title = $(".features_items h2.title");
    private final ElementsCollection cards = $$(".features_items .product-image-wrapper");

    public String title() {
        return title.shouldBe(visible).text();
    }

    public List<ProductCard> products() {
        return cards.asFixedIterable().stream().map(ProductCard::new).toList();
    }

    public List<String> productNames() {
        return products().stream().map(ProductCard::name).toList();
    }

    public int productCount() {
        return cards.size();
    }

    public ProductCard product(int index) {
        return new ProductCard(cards.get(index));
    }

    public ProductCard product(String name) {
        return products().stream()
                .filter(card -> card.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No product named '" + name + "' on the page"));
    }

    public List<Product> productData() {
        return products().stream().map(ProductCard::toProduct).toList();
    }
}
