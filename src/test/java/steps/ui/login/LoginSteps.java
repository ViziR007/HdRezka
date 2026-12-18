package steps.ui.login;

import datastore.WorldOfData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import model.dto.UserAccount;
import model.ui.pages.LoginPage;
import model.ui.pages.common.HeaderBlock;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginSteps {

    private final LoginPage loginPage = new LoginPage();
    private final HeaderBlock headerBlock = new HeaderBlock();
    private final WorldOfData worldOfData;

    public LoginSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Given("user logs in as the registered user")
    public void userLogsInAsTheRegisteredUser() {
        UserAccount user = worldOfData.getRegisteredUser();
        loginPage.openLoginPage();
        loginPage.logIn(user.getEmail(), user.getPassword());
    }

    @Then("header shows the registered user is logged in")
    public void headerShowsTheRegisteredUserIsLoggedIn() {
        assertThat(headerBlock.getLoggedInUserName()).isEqualTo(worldOfData.getRegisteredUser().getName());
    }
}
