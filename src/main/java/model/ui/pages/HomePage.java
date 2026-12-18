package model.ui.pages;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;
import static params.GeneralParam.TIMEOUT_MILLISECONDS;
import static params.UrlParams.HOME_PAGE;

public class HomePage extends ProductListPage {

    private final SelenideElement slider = $(By.xpath("//div[@id='slider-carousel']"));

    public void openHomePage() {
        openPage(HOME_PAGE);
        waitForElementVisible(slider);
    }

    public boolean isSliderDisplayed() {
        return isElementDisplayedWithWait(slider, TIMEOUT_MILLISECONDS);
    }
}
