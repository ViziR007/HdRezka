package model.ui.pages;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;
import static params.GeneralParam.TIMEOUT_MILLISECONDS;

/** "/payment": the card form. Tests stop here and never type card details. */
public class PaymentPage extends BaseClass {

    private final SelenideElement payAndConfirmBtn = $(By.xpath("//button[@data-qa='pay-button']"));

    public boolean isPaymentFormDisplayed() {
        return isElementDisplayedWithWait(payAndConfirmBtn, TIMEOUT_MILLISECONDS);
    }
}
