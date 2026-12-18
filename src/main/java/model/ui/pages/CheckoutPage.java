package model.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * "/checkout": delivery address and the order review before payment.
 * The page only reads and clicks; whether the values are right is decided in the steps.
 */
public class CheckoutPage extends BaseClass {

    private final ElementsCollection deliveryAddressLines =
            $$(By.xpath("//ul[@id='address_delivery']/li[not(contains(@class,'address_title'))]"));
    private final SelenideElement totalAmount =
            $(By.xpath("//div[@id='cart_info']//tr[.//b[text()='Total Amount']]//p[@class='cart_total_price']"));
    private final SelenideElement placeOrderBtn = $(By.xpath("//a[contains(@class,'check_out') and text()='Place Order']"));

    private SelenideElement getProductRow(String productName) {
        return $(By.xpath("//div[@id='cart_info']//tr[.//td[@class='cart_description']//a[normalize-space()=\""
                + productName + "\"]]"));
    }

    /** Lines of the "Your delivery address" box, without its heading. */
    public List<String> getDeliveryAddressLines() {
        waitForElementVisible(deliveryAddressLines.first());
        return getTextsOfElements(deliveryAddressLines);
    }

    public int getProductQuantity(String productName) {
        return Integer.parseInt(getTextOfVisibleElement(getProductRow(productName).$(By.xpath(".//td[@class='cart_quantity']/button"))));
    }

    public String getProductTotal(String productName) {
        return getTextOfVisibleElement(getProductRow(productName).$(By.xpath(".//p[@class='cart_total_price']")));
    }

    public String getTotalAmount() {
        return getTextOfVisibleElement(totalAmount);
    }

    public void clickOnPlaceOrderBtn() {
        clickOnVisibleElementWithScrollTo(placeOrderBtn);
    }
}
