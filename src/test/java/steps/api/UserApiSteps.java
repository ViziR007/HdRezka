package steps.api;

import datastore.WorldOfData;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import model.api.dto.ApiResult;
import model.api.services.UserApi;
import model.data.UserAccountFactory;
import model.dto.UserAccount;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test data through the API: a new account in about a second instead of filling the sign-up form in the browser.
 * The class that creates the account also deletes it, so every scenario leaves the site as it found it.
 */
public class UserApiSteps {

    private static final Logger LOGGER = LogManager.getLogger(UserApiSteps.class);
    private static final int CREATED = 201;
    private static final int OK = 200;

    private final UserApi userApi = new UserApi();
    private final WorldOfData worldOfData;

    public UserApiSteps(WorldOfData worldOfData) {
        this.worldOfData = worldOfData;
    }

    @Given("a registered user exists")
    public void aRegisteredUserExists() {
        UserAccount user = UserAccountFactory.newUser();
        ApiResult result = userApi.createAccount(user);
        assertThat(result.getResponseCode())
                .as("create account %s: %s", user.getEmail(), result.getMessage())
                .isEqualTo(CREATED);
        worldOfData.setRegisteredUser(user);
    }

    /**
     * Runs after the browser hooks (lower order runs later), even when the scenario failed.
     * A failed clean-up is logged, not thrown: it must not hide the scenario's own result.
     */
    @After(order = 70)
    public void deleteRegisteredUser(Scenario scenario) {
        if (!worldOfData.hasRegisteredUser()) {
            return;
        }
        UserAccount user = worldOfData.getRegisteredUser();
        try {
            ApiResult result = userApi.deleteAccount(user.getEmail(), user.getPassword());
            if (result.getResponseCode() != OK) {
                LOGGER.warn("Account {} was not deleted: {}", user.getEmail(), result.getMessage());
                scenario.log("Clean-up: account " + user.getEmail() + " was not deleted: " + result.getMessage());
            }
        } catch (IllegalStateException e) {
            LOGGER.warn("Account {} was not deleted", user.getEmail(), e);
            scenario.log("Clean-up: account " + user.getEmail() + " was not deleted: " + e.getMessage());
        }
    }
}
