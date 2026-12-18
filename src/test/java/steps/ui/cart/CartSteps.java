package steps.ui.cart;

import datastore.WorldOfData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.ui.dto.Product;
import model.ui.pages.CartPage;
import model.ui.pages.common.CartModalBlock;

import static org.assertj.core.api.Assertions.assertThat;

public class CartSteps {

    private static final String CONTINUE_SHOPPING_BTN = "Continue Shopping";
    private static final String VIEW_CART_LINK = "View Cart";

    private final CartPage cartPage = new CartPage();
    private final CartModalBlock cartModalBlock = new CartModalBlock();
    private final WorldOfData worldOfData;

    public CartSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Then("cart pop-up shows {string} with message {string}")
    public void cartPopUpShowsWithMessage(String expectedTitle, String expectedMessage) {
        assertThat(cartModalBlock.getModalTitle()).isEqualTo(expectedTitle);
        assertThat(cartModalBlock.getModalMessage()).isEqualTo(expectedMessage);
    }

    @When("user clicks {string} in cart pop-up")
    public void userClicksInCartPopUp(String button) {
        switch (button) {
            case CONTINUE_SHOPPING_BTN -> cartModalBlock.clickOnContinueShoppingBtn();
            case VIEW_CART_LINK -> cartModalBlock.clickOnViewCartLink();
            default -> throw new IllegalArgumentException("Unknown cart pop-up button: " + button);
        }
    }

    @Then("cart contains only the remembered products")
    public void cartContainsOnlyTheRememberedProducts() {
        assertThat(cartPage.getProductNames()).containsExactlyInAnyOrderElementsOf(
                worldOfData.getRememberedProducts().stream().map(Product::getName).toList());
    }

    @Then("remembered product has price as in the list and quantity {int} in cart")
    public void rememberedProductHasPriceAndQuantityInCart(int expectedQuantity) {
        Product product = worldOfData.getLastRememberedProduct();
        assertThat(cartPage.getProductPrice(product.getName())).isEqualTo(product.getPrice());
        assertThat(cartPage.getProductQuantity(product.getName())).isEqualTo(expectedQuantity);
    }

    @Then("cart shows product {string} with quantity {int} and total {string}")
    public void cartShowsProductWithQuantityAndTotal(String productName, int expectedQuantity, String expectedTotal) {
        assertThat(cartPage.getProductQuantity(productName)).isEqualTo(expectedQuantity);
        assertThat(cartPage.getProductTotal(productName)).isEqualTo(expectedTotal);
    }

    @Then("cart is empty")
    public void cartIsEmpty() {
        assertThat(cartPage.isCartEmpty()).as("cart is empty").isTrue();
    }
}
