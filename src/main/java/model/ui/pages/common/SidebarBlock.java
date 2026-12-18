package model.ui.pages.common;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;
import params.lib.BrandEnum;
import params.lib.CategoryEnum;

import static com.codeborne.selenide.Selenide.$;
import static params.GeneralParam.SHORT_TIMEOUT_MILLISECONDS;
import static params.UrlParams.BRAND_PRODUCTS_PAGE;
import static params.UrlParams.CATEGORY_PRODUCTS_PAGE;

/** Left sidebar with the two filters: "Category" (accordion) and "Brands". */
public class SidebarBlock extends BaseClass {

    private final SelenideElement categoryBlock = $(By.xpath("//div[@id='accordian']"));
    private final SelenideElement brandsBlock = $(By.xpath("//div[@class='brands-name']"));

    private SelenideElement getSectionToggle(String section) {
        return $(By.xpath("//div[@id='accordian']//a[@href='#" + section + "']"));
    }

    private SelenideElement getSubCategoryLink(CategoryEnum category) {
        return $(By.xpath("//div[@id='" + category.getSection() + "']//a[@href='"
                + CATEGORY_PRODUCTS_PAGE + category.getId() + "']"));
    }

    private SelenideElement getBrandLink(BrandEnum brand) {
        return $(By.xpath("//div[@class='brands-name']//a[@href=\"" + BRAND_PRODUCTS_PAGE
                + brand.getDisplayName() + "\"]"));
    }

    public void selectCategory(CategoryEnum category) {
        // Sub-categories sit in a collapsed panel: expand the section first.
        clickOnVisibleElementWithScrollTo(getSectionToggle(category.getSection()));
        clickOnVisibleElement(getSubCategoryLink(category));
    }

    public void selectBrand(BrandEnum brand) {
        clickOnVisibleElementWithScrollTo(getBrandLink(brand));
    }

    /** The number in brackets next to a brand, e.g. 6 for "(6) Polo". */
    public int getProductCountShownForBrand(BrandEnum brand) {
        String count = getTextOfVisibleElement(getBrandLink(brand).$(By.xpath("./span")));
        return Integer.parseInt(count.replaceAll("\\D", ""));
    }

    public boolean areFiltersDisplayed() {
        return isElementDisplayedWithWait(categoryBlock, SHORT_TIMEOUT_MILLISECONDS)
                && isElementDisplayedWithWait(brandsBlock, SHORT_TIMEOUT_MILLISECONDS);
    }
}
