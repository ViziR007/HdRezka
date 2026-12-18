package steps.ui.checkout;

import datastore.WorldOfData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import model.dto.UserAccount;
import model.ui.pages.CartPage;
import model.ui.pages.CheckoutPage;
import model.ui.pages.PaymentPage;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutSteps {

    private final CartPage cartPage = new CartPage();
    private final CheckoutPage checkoutPage = new CheckoutPage();
    private final PaymentPage paymentPage = new PaymentPage();
    private final WorldOfData worldOfData;

    public CheckoutSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @When("user proceeds to checkout")
    public void userProceedsToCheckout() {
        cartPage.clickOnProceedToCheckoutBtn();
    }

    /** Soft assertions: one run shows every wrong value of the row, not only the first one. */
    @Then("order review shows product {string} with quantity {int} and total {string}")
    public void orderReviewShowsProduct(String productName, int expectedQuantity, String expectedTotal) {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(checkoutPage.getProductQuantity(productName)).as("quantity of %s", productName)
                    .isEqualTo(expectedQuantity);
            softly.assertThat(checkoutPage.getProductTotal(productName)).as("total of %s", productName)
                    .isEqualTo(expectedTotal);
        });
    }

    @Then("order total amount is {string}")
    public void orderTotalAmountIs(String expectedTotal) {
        assertThat(checkoutPage.getTotalAmount()).isEqualTo(expectedTotal);
    }

    @Then("delivery address is the registered user's address")
    public void deliveryAddressIsTheRegisteredUsersAddress() {
        assertThat(checkoutPage.getDeliveryAddressLines())
                .containsExactlyElementsOf(expectedAddressLines(worldOfData.getRegisteredUser()));
    }

    @When("user places the order")
    public void userPlacesTheOrder() {
        checkoutPage.clickOnPlaceOrderBtn();
    }

    @Then("payment form is displayed")
    public void paymentFormIsDisplayed() {
        assertThat(paymentPage.isPaymentFormDisplayed()).as("payment form is displayed").isTrue();
    }

    /** How the site prints an address: built from the same user the API created, never typed by hand. */
    private List<String> expectedAddressLines(UserAccount user) {
        return List.of(
                user.getTitle() + ". " + user.getFirstName() + " " + user.getLastName(),
                user.getCompany(),
                user.getAddress1(),
                user.getAddress2(),
                user.getCity() + " " + user.getState() + " " + user.getZipcode(),
                user.getCountry(),
                user.getMobileNumber());
    }
}
