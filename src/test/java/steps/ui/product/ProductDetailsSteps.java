package steps.ui.product;

import datastore.WorldOfData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.dto.Product;
import model.ui.pages.ProductDetailsPage;
import org.assertj.core.api.SoftAssertions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductDetailsSteps {

    private final ProductDetailsPage productDetailsPage = new ProductDetailsPage();
    private final WorldOfData worldOfData;

    public ProductDetailsSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Given("user opens details page of product with id {int}")
    public void userOpensDetailsPageOfProductWithId(int productId) {
        productDetailsPage.openProductDetailsPage(productId);
    }

    @When("user sets quantity {int} and adds the product to cart")
    public void userSetsQuantityAndAddsTheProductToCart(int quantity) {
        productDetailsPage.setQuantity(quantity);
        productDetailsPage.clickOnAddToCartBtn();
    }

    @Then("details page shows the remembered product")
    public void detailsPageShowsTheRememberedProduct() {
        Product expected = worldOfData.getLastRememberedProduct();
        assertThat(productDetailsPage.getProductName()).isEqualTo(expected.getName());
        assertThat(productDetailsPage.getProductPrice()).isEqualTo(expected.getPrice());
    }

    /** Each table row is "field | expected value"; all mismatches are reported at once. */
    @Then("product details are:")
    public void productDetailsAre(Map<String, String> expectedDetails) {
        SoftAssertions softly = new SoftAssertions();
        expectedDetails.forEach((field, expected) ->
                softly.assertThat(readField(field)).as(field).isEqualTo(expected));
        softly.assertAll();
    }

    private String readField(String field) {
        return switch (field) {
            case "Name" -> productDetailsPage.getProductName();
            case "Category" -> productDetailsPage.getProductCategory();
            case "Price" -> productDetailsPage.getProductPrice();
            default -> productDetailsPage.getFieldValue(field);
        };
    }
}
