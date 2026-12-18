package model.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import model.ui.dto.Product;
import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.IntStream;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * Any page with a grid of products under a heading: home page, all products,
 * a category, a brand or search results. Products are addressed by position, from 1.
 */
public class ProductListPage extends BaseClass {

    private static final String PRODUCT_CARD_XPATH =
            "(//div[@class='features_items']//div[@class='product-image-wrapper'])";

    private final SelenideElement listTitle = $(By.xpath("//div[@class='features_items']/h2[contains(@class,'title')]"));
    private final ElementsCollection productCards = $$(By.xpath(PRODUCT_CARD_XPATH));
    private final ElementsCollection productNames =
            $$(By.xpath(PRODUCT_CARD_XPATH + "//div[contains(@class,'productinfo')]/p"));

    private SelenideElement getProductCard(int position) {
        return $(By.xpath(PRODUCT_CARD_XPATH + "[" + position + "]"));
    }

    public String getListTitle() {
        return getTextOfVisibleElement(listTitle);
    }

    public void waitForListTitle(String expectedTitle) {
        waitForElementText(listTitle, expectedTitle);
    }

    public int getProductsCount() {
        return getElementsCount(productCards);
    }

    public List<String> getProductNames() {
        return getTextsOfElements(productNames);
    }

    public Product getProduct(int position) {
        SelenideElement card = getProductCard(position);
        return new Product(
                getTextOfVisibleElement(card.$(By.xpath(".//div[contains(@class,'productinfo')]/p"))),
                getTextOfVisibleElement(card.$(By.xpath(".//div[contains(@class,'productinfo')]/h2"))));
    }

    public List<Product> getAllProducts() {
        return IntStream.rangeClosed(1, getProductsCount()).mapToObj(this::getProduct).toList();
    }

    public void addProductToCart(int position) {
        SelenideElement card = getProductCard(position);
        // On hover an overlay with its own "Add to cart" button covers the card.
        hoverOnElement(card);
        clickOnVisibleElement(card.$(By.xpath(".//div[@class='product-overlay']//a[contains(@class,'add-to-cart')]")));
    }

    public void openProductDetails(int position) {
        clickOnVisibleElementWithScrollTo(getProductCard(position).$(By.xpath(".//a[contains(@href,'/product_details/')]")));
    }
}
