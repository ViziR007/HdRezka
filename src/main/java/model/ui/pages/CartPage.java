package model.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static params.GeneralParam.TIMEOUT_MILLISECONDS;
import static params.UrlParams.CART_PAGE;

/** "/view_cart": the table of products in the cart. */
public class CartPage extends BaseClass {

    private final SelenideElement cartTable = $(By.xpath("//table[@id='cart_info_table']"));
    private final ElementsCollection productNames = $$(By.xpath("//table[@id='cart_info_table']//td[@class='cart_description']/h4"));
    private final SelenideElement emptyCartMessage = $(By.xpath("//*[@id='empty_cart']"));
    private final SelenideElement proceedToCheckoutBtn = $(By.xpath("//a[contains(@class,'check_out') and text()='Proceed To Checkout']"));

    private SelenideElement getProductRow(String productName) {
        return $(By.xpath("//table[@id='cart_info_table']//tr[.//td[@class='cart_description']/h4[normalize-space()=\""
                + productName + "\"]]"));
    }

    public void openCartPage() {
        openPage(CART_PAGE);
    }

    public List<String> getProductNames() {
        waitForElementVisible(cartTable);
        return getTextsOfElements(productNames);
    }

    public String getProductPrice(String productName) {
        return getTextOfVisibleElement(getProductRow(productName).$(By.xpath(".//td[@class='cart_price']/p")));
    }

    public int getProductQuantity(String productName) {
        return Integer.parseInt(getTextOfVisibleElement(getProductRow(productName).$(By.xpath(".//td[@class='cart_quantity']/button"))));
    }

    public String getProductTotal(String productName) {
        return getTextOfVisibleElement(getProductRow(productName).$(By.xpath(".//p[@class='cart_total_price']")));
    }

    public void clickOnProceedToCheckoutBtn() {
        clickOnVisibleElement(proceedToCheckoutBtn);
    }

    public boolean isCartEmpty() {
        return isElementDisplayedWithWait(emptyCartMessage, TIMEOUT_MILLISECONDS);
    }
}
