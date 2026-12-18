package model.ui.pages.common;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;

/** The "Added!" pop-up shown after a product is added to the cart. */
public class CartModalBlock extends BaseClass {

    private final SelenideElement modal = $(By.xpath("//div[@id='cartModal']"));
    private final SelenideElement modalTitle = $(By.xpath("//div[@id='cartModal']//h4[contains(@class,'modal-title')]"));
    private final SelenideElement modalMessage = $(By.xpath("//div[@id='cartModal']//div[@class='modal-body']/p[1]"));
    private final SelenideElement continueShoppingBtn = $(By.xpath("//div[@id='cartModal']//button[contains(@class,'close-modal')]"));
    private final SelenideElement viewCartLink = $(By.xpath("//div[@id='cartModal']//a[@href='/view_cart']"));

    public String getModalTitle() {
        return getTextOfVisibleElement(modalTitle);
    }

    public String getModalMessage() {
        return getTextOfVisibleElement(modalMessage);
    }

    public void clickOnContinueShoppingBtn() {
        clickOnVisibleElement(continueShoppingBtn);
        waitForElementHidden(modal);
    }

    public void clickOnViewCartLink() {
        clickOnVisibleElement(viewCartLink);
    }
}
