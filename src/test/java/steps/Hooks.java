package steps;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;

import static driver.Browser.setupBrowser;
import static driver.baseclass.BaseClass.closeBrowser;

/**
 * Runs around every scenario. Cucumber runs {@code @Before} hooks from the lowest
 * order up and {@code @After} hooks from the highest order down.
 */
public class Hooks {

    private static final Logger LOGGER = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void setupBrowserHook(Scenario scenario) {
        setupBrowser();
        LOGGER.info("Scenario '{}' started", scenario.getName());
    }

    /** A failed AssertJ check is not a Selenide error, so take the screenshot here. */
    @After(order = 90)
    public void attachScreenshotOnFailure(Scenario scenario) {
        if (scenario.isFailed() && WebDriverRunner.hasWebDriverStarted()) {
            byte[] screenshot = Selenide.screenshot(OutputType.BYTES);
            if (screenshot != null) {
                scenario.attach(screenshot, "image/png", "Screenshot on failure");
            }
        }
    }

    /** A fresh browser per scenario: the cart and cookies never leak into the next one. */
    @After(order = 80)
    public void closeBrowserHook(Scenario scenario) {
        closeBrowser();
        LOGGER.info("Scenario '{}' finished: {}", scenario.getName(), scenario.getStatus());
    }
}
