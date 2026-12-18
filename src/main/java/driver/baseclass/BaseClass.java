package driver.baseclass;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.ex.UIAssertionError;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.clearBrowserCookies;
import static com.codeborne.selenide.Selenide.clearBrowserLocalStorage;
import static params.GeneralParam.OPEN_PAGE_ATTEMPTS;
import static params.GeneralParam.OVERLOAD_RETRY_PAUSE_MILLISECONDS;
import static params.GeneralParam.SERVER_OVERLOAD_TEXT;

/**
 * Base for every page object: the actions pages are built from.
 * Every action waits for the element itself, so pages never need {@code Thread.sleep}.
 */
public class BaseClass {

    private static final Logger LOGGER = LogManager.getLogger(BaseClass.class);

    public static void closeBrowser() {
        Selenide.closeWebDriver();
    }

    public static void clearBrowserData() {
        if (WebDriverRunner.hasWebDriverStarted()) {
            clearBrowserCookies();
            clearBrowserLocalStorage();
        }
    }

    public static String getCurrentUrl() {
        return WebDriverRunner.url();
    }

    public static void returnToPreviousPage() {
        Selenide.back();
    }

    /**
     * Opens a page by its path. If the browser fails to load it, or the site answers with its
     * "under heavy load" page, waits a little and tries again before the test fails.
     */
    protected void openPage(String path) {
        for (int attempt = 1; attempt <= OPEN_PAGE_ATTEMPTS; attempt++) {
            LOGGER.info("Open '{}' (attempt {} of {})", path, attempt, OPEN_PAGE_ATTEMPTS);
            try {
                Selenide.open(path);
                if (!isServerOverloaded()) {
                    return;
                }
                LOGGER.warn("Site is overloaded on '{}'", path);
            } catch (WebDriverException e) {
                LOGGER.warn("Could not open '{}': {}", path, e.getMessage());
            }
            if (attempt < OPEN_PAGE_ATTEMPTS) {
                // Back-off for an overloaded server, not a wait for an element.
                Selenide.sleep(OVERLOAD_RETRY_PAUSE_MILLISECONDS);
            }
        }
        throw new IllegalStateException("Page '" + path + "' did not open after " + OPEN_PAGE_ATTEMPTS + " attempts");
    }

    private boolean isServerOverloaded() {
        return $(By.xpath("//body")).getText().contains(SERVER_OVERLOAD_TEXT);
    }

    protected void setValueToVisibleElement(SelenideElement element, String value) {
        element.shouldBe(visible).setValue(value);
    }

    protected void clickOnVisibleElement(SelenideElement element) {
        element.shouldBe(visible).click();
    }

    protected void clickOnVisibleElementWithScrollTo(SelenideElement element) {
        element.scrollIntoCenter().shouldBe(visible).click();
    }

    protected void hoverOnElement(SelenideElement element) {
        element.scrollIntoCenter().shouldBe(visible).hover();
    }

    protected String getTextOfVisibleElement(SelenideElement element) {
        return element.shouldBe(visible).getText().trim();
    }

    protected String getValueOfElement(SelenideElement element) {
        return element.shouldBe(visible).getValue();
    }

    protected List<String> getTextsOfElements(ElementsCollection elements) {
        return elements.texts().stream().map(String::trim).toList();
    }

    protected int getElementsCount(ElementsCollection elements) {
        return elements.size();
    }

    protected void waitForElementVisible(SelenideElement element) {
        element.shouldBe(visible);
    }

    protected void waitForElementHidden(SelenideElement element) {
        element.shouldBe(hidden);
    }

    protected void waitForElementText(SelenideElement element, String expectedText) {
        element.shouldHave(text(expectedText));
    }

    /** True if the element shows up within the timeout; false instead of failing the test. */
    protected boolean isElementDisplayedWithWait(SelenideElement element, long timeoutMilliseconds) {
        try {
            element.shouldBe(visible, Duration.ofMillis(timeoutMilliseconds));
            return true;
        } catch (UIAssertionError e) {
            return false;
        }
    }
}
