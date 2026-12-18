package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Entry point: TestNG runs every Cucumber scenario as a test.
 * Which scenarios run is chosen by tags: {@code -Dcucumber.filter.tags="@smoke"}.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "steps",
        plugin = {
            "pretty",
            "summary",
            "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
            "json:build/cucumber/cucumber.json",
            "rerun:build/cucumber/rerun.txt"
        })
public class RunCucumberTest extends AbstractTestNGCucumberTests {

    /** Scenarios run in parallel; the number of threads is the "dataproviderthreadcount" property. */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
