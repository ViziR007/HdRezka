package steps.ui.search;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.pages.ProductsPage;

import static org.assertj.core.api.Assertions.assertThat;

public class SearchSteps {

    private final ProductsPage productsPage = new ProductsPage();

    @When("user searches for {string}")
    public void userSearchesFor(String query) {
        productsPage.searchProduct(query);
    }

    @Then("search field contains {string}")
    public void searchFieldContains(String expectedQuery) {
        assertThat(productsPage.getSearchFieldValue()).isEqualTo(expectedQuery);
    }
}
