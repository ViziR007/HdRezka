package steps.ui.navigation;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.pages.HomePage;
import model.ui.pages.ProductsPage;
import model.ui.pages.common.HeaderBlock;
import model.ui.pages.common.SidebarBlock;

import static driver.baseclass.BaseClass.getCurrentUrl;
import static org.assertj.core.api.Assertions.assertThat;

public class NavigationSteps {

    private final HomePage homePage = new HomePage();
    private final ProductsPage productsPage = new ProductsPage();
    private final HeaderBlock headerBlock = new HeaderBlock();
    private final SidebarBlock sidebarBlock = new SidebarBlock();

    @Given("user opens home page")
    public void userOpensHomePage() {
        homePage.openHomePage();
    }

    @Given("user opens products page")
    public void userOpensProductsPage() {
        productsPage.openProductsPage();
    }

    @When("user clicks on {string} link in header")
    public void userClicksOnLinkInHeader(String linkText) {
        headerBlock.clickOnHeaderLink(linkText);
    }

    @Then("page url ends with {string}")
    public void pageUrlEndsWith(String expectedEnding) {
        assertThat(getCurrentUrl()).endsWith(expectedEnding);
    }

    @Then("page url contains {string}")
    public void pageUrlContains(String expectedPart) {
        assertThat(getCurrentUrl()).contains(expectedPart);
    }

    @Then("slider is displayed on home page")
    public void sliderIsDisplayedOnHomePage() {
        assertThat(homePage.isSliderDisplayed()).as("slider is displayed").isTrue();
    }

    @Then("category and brand filters are displayed")
    public void categoryAndBrandFiltersAreDisplayed() {
        assertThat(sidebarBlock.areFiltersDisplayed()).as("category and brand filters are displayed").isTrue();
    }
}
