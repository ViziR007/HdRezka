package model.ui.pages;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;
import static params.UrlParams.PRODUCT_DETAILS_PAGE;

/** "/product_details/{id}": name, category, price, availability, condition, brand. */
public class ProductDetailsPage extends BaseClass {

    private static final String INFO_XPATH = "//div[@class='product-information']";

    private final SelenideElement productName = $(By.xpath(INFO_XPATH + "/h2"));
    private final SelenideElement productCategory = $(By.xpath(INFO_XPATH + "/p[starts-with(normalize-space(),'Category:')]"));
    private final SelenideElement productPrice = $(By.xpath(INFO_XPATH + "/span/span"));
    private final SelenideElement quantityField = $(By.xpath("//input[@id='quantity']"));
    private final SelenideElement addToCartBtn = $(By.xpath(INFO_XPATH + "//button[contains(@class,'cart')]"));

    private SelenideElement getLabelledField(String label) {
        return $(By.xpath(INFO_XPATH + "/p[b[normalize-space()='" + label + ":']]"));
    }

    public void openProductDetailsPage(int productId) {
        openPage(PRODUCT_DETAILS_PAGE + productId);
        waitForElementVisible(productName);
    }

    public String getProductName() {
        return getTextOfVisibleElement(productName);
    }

    /** E.g. "Women > Tops", without the "Category:" label. */
    public String getProductCategory() {
        return getTextOfVisibleElement(productCategory).replace("Category:", "").trim();
    }

    public String getProductPrice() {
        return getTextOfVisibleElement(productPrice);
    }

    /** Reads "<p><b>Brand:</b> Polo</p>" as "Polo"; works for Availability, Condition, Brand. */
    public String getFieldValue(String label) {
        return getTextOfVisibleElement(getLabelledField(label)).replace(label + ":", "").trim();
    }

    public void setQuantity(int quantity) {
        setValueToVisibleElement(quantityField, String.valueOf(quantity));
    }

    public void clickOnAddToCartBtn() {
        clickOnVisibleElement(addToCartBtn);
    }
}
