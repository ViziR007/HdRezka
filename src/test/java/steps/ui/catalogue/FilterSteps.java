package steps.ui.catalogue;

import datastore.WorldOfData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.pages.ProductListPage;
import model.ui.pages.common.SidebarBlock;
import params.lib.BrandEnum;
import params.lib.CategoryEnum;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public class FilterSteps {

    private final SidebarBlock sidebarBlock = new SidebarBlock();
    private final ProductListPage productListPage = new ProductListPage();
    private final WorldOfData worldOfData;

    public FilterSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Given("user selects category {string} {string} in sidebar")
    public void userSelectsCategoryInSidebar(String section, String subCategory) {
        sidebarBlock.selectCategory(CategoryEnum.of(section, subCategory));
    }

    @When("user selects brand {string} in sidebar")
    public void userSelectsBrandInSidebar(String brand) {
        sidebarBlock.selectBrand(BrandEnum.of(brand));
    }

    @Given("user remembers the product counter of brand {string}")
    public void userRemembersTheProductCounterOfBrand(String brand) {
        worldOfData.setExpectedProductCount(sidebarBlock.getProductCountShownForBrand(BrandEnum.of(brand)));
    }

    @Then("number of listed products equals the remembered counter")
    public void numberOfListedProductsEqualsTheRememberedCounter() {
        assertThat(productListPage.getProductsCount())
                .as("products on the page vs the counter next to the brand")
                .isEqualTo(worldOfData.getExpectedProductCount());
    }

    @Then("sum of all brand counters equals number of listed products")
    public void sumOfAllBrandCountersEqualsNumberOfListedProducts() {
        int sumOfCounters = Arrays.stream(BrandEnum.values())
                .mapToInt(sidebarBlock::getProductCountShownForBrand)
                .sum();
        assertThat(sumOfCounters).as("sum of all brand counters").isEqualTo(productListPage.getProductsCount());
    }
}
