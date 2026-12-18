package model.ui.pages;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;
import static params.UrlParams.PRODUCTS_PAGE;

/** "/products": the full catalogue with a search box on top. */
public class ProductsPage extends ProductListPage {

    public static final String ALL_PRODUCTS_TITLE = "All Products";
    public static final String SEARCHED_PRODUCTS_TITLE = "Searched Products";

    private final SelenideElement searchField = $(By.xpath("//input[@id='search_product']"));
    private final SelenideElement searchBtn = $(By.xpath("//button[@id='submit_search']"));

    public void openProductsPage() {
        openPage(PRODUCTS_PAGE);
        waitForListTitle(ALL_PRODUCTS_TITLE);
    }

    public void searchProduct(String query) {
        setValueToVisibleElement(searchField, query);
        clickOnVisibleElement(searchBtn);
        waitForListTitle(SEARCHED_PRODUCTS_TITLE);
    }

    public String getSearchFieldValue() {
        return getValueOfElement(searchField);
    }
}
