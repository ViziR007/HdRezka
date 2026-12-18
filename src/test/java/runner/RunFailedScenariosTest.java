package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Second attempt for the scenarios that failed in {@link RunCucumberTest}: Cucumber lists
 * them in build/cucumber/rerun.txt. Run with {@code ./gradlew rerunFailed}.
 * It is for failures caused by the environment (the site was overloaded), not for hiding bugs:
 * a scenario that fails twice is a real failure, and the first run's report still shows it.
 */
@CucumberOptions(
        features = "@build/cucumber/rerun.txt",
        glue = "steps",
        plugin = {
            "pretty",
            "summary",
            "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
            "json:build/cucumber/cucumber-rerun.json"
        })
public class RunFailedScenariosTest extends AbstractTestNGCucumberTests {
}
