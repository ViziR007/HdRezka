package steps.ui.catalogue;

import datastore.WorldOfData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.pages.ProductDetailsPage;
import model.ui.pages.ProductListPage;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

import static driver.baseclass.BaseClass.returnToPreviousPage;
import static org.assertj.core.api.Assertions.assertThat;

/** Steps for any page with a product grid: catalogue, category, brand, search results. */
public class ProductListSteps {

    private final ProductListPage productListPage = new ProductListPage();
    private final ProductDetailsPage productDetailsPage = new ProductDetailsPage();
    private final WorldOfData worldOfData;

    public ProductListSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Then("product list {string} contains products")
    public void productListContainsProducts(String expectedTitle) {
        assertThat(productListPage.getListTitle()).isEqualToIgnoringCase(expectedTitle);
        assertThat(productListPage.getProductsCount()).as("products in '%s'", expectedTitle).isPositive();
    }

    @Given("user remembers the names of listed products")
    public void userRemembersTheNamesOfListedProducts() {
        worldOfData.setRememberedProductNames(productListPage.getProductNames());
    }

    @Given("user remembers product number {int} in the list")
    public void userRemembersProductNumberInTheList(int position) {
        worldOfData.rememberProduct(productListPage.getProduct(position));
    }

    @When("user opens details of product number {int}")
    public void userOpensDetailsOfProductNumber(int position) {
        productListPage.openProductDetails(position);
    }

    @When("user adds product number {int} to cart")
    public void userAddsProductNumberToCart(int position) {
        productListPage.addProductToCart(position);
    }

    @Then("none of the remembered products is listed")
    public void noneOfTheRememberedProductsIsListed() {
        assertThat(productListPage.getProductNames()).doesNotContainAnyElementsOf(worldOfData.getRememberedProductNames());
    }

    @Then("listed products are the same as the remembered ones")
    public void listedProductsAreTheSameAsTheRememberedOnes() {
        assertThat(productListPage.getProductNames())
                .containsExactlyInAnyOrderElementsOf(worldOfData.getRememberedProductNames());
    }

    @Then("listed products include:")
    public void listedProductsInclude(List<String> expectedNames) {
        assertThat(productListPage.getProductNames()).containsAll(expectedNames);
    }

    @Then("no products are listed")
    public void noProductsAreListed() {
        assertThat(productListPage.getProductsCount()).isZero();
    }

    @Then("name of every listed product contains {string}")
    public void nameOfEveryListedProductContains(String word) {
        assertThat(productListPage.getProductNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase(word));
    }

    @Then("details page of every listed product shows category {string}")
    public void detailsPageOfEveryListedProductShowsCategory(String expectedCategory) {
        checkEveryListedProductDetails("Category", expectedCategory);
    }

    @Then("details page of every listed product shows brand {string}")
    public void detailsPageOfEveryListedProductShowsBrand(String expectedBrand) {
        checkEveryListedProductDetails("Brand", expectedBrand);
    }

    /** Opens each product's details in turn and checks one field, reporting all mismatches at once. */
    private void checkEveryListedProductDetails(String field, String expectedValue) {
        int count = productListPage.getProductsCount();
        assertThat(count).as("products on the page").isPositive();

        SoftAssertions softly = new SoftAssertions();
        for (int position = 1; position <= count; position++) {
            String name = productListPage.getProduct(position).getName();
            productListPage.openProductDetails(position);
            String actual = "Category".equals(field)
                    ? productDetailsPage.getProductCategory()
                    : productDetailsPage.getFieldValue(field);
            softly.assertThat(actual).as("%s of '%s'", field, name).isEqualTo(expectedValue);
            returnToPreviousPage();
        }
        softly.assertAll();
    }
}
