package model.ui.pages.common;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;

/** Top navigation bar, the same on every page. */
public class HeaderBlock extends BaseClass {

    private final SelenideElement loggedInUserName = $(By.xpath("//header[@id='header']//a[contains(.,'Logged in as')]/b"));

    // Links start with an icon glyph, so the text is matched by its last text node, not the whole link.
    private SelenideElement getHeaderLink(String linkText) {
        return $(By.xpath("//header[@id='header']//ul[contains(@class,'navbar-nav')]"
                + "//a[normalize-space(text()[last()])='" + linkText + "']"));
    }

    /** Clicks a header link by its visible text: "Home", "Products", "Cart"... */
    public void clickOnHeaderLink(String linkText) {
        clickOnVisibleElement(getHeaderLink(linkText));
    }

    /** The name in "Logged in as NAME"; the element is there only for a logged-in user. */
    public String getLoggedInUserName() {
        return getTextOfVisibleElement(loggedInUserName);
    }
}
