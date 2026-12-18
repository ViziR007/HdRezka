package driver;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;
import java.util.stream.Collectors;

import static params.GeneralParam.BASE_URL;
import static params.GeneralParam.BROWSER;
import static params.GeneralParam.BROWSER_SIZE;
import static params.GeneralParam.HEADLESS;
import static params.GeneralParam.PAGE_LOAD_TIMEOUT_MILLISECONDS;
import static params.GeneralParam.TIMEOUT_MILLISECONDS;

/** Selenide settings, applied once before the first scenario. */
public final class Browser {

    /**
     * The site serves Google ads and a consent pop-up that cover buttons at random.
     * Chrome resolves these hosts to nowhere, so they never load.
     */
    private static final List<String> AD_HOSTS = List.of(
            "*.googlesyndication.com",
            "*.doubleclick.net",
            "*.googleadservices.com",
            "*.adtrafficquality.google",
            "fundingchoicesmessages.google.com");

    private static final Object LOCK = new Object();
    private static boolean configured;

    private Browser() {
    }

    /** Scenarios run in parallel threads; the lock makes sure settings are applied only once. */
    public static void setupBrowser() {
        synchronized (LOCK) {
            if (configured) {
                return;
            }
            Configuration.baseUrl = BASE_URL;
            Configuration.browser = BROWSER;
            Configuration.headless = HEADLESS;
            Configuration.browserSize = BROWSER_SIZE;
            Configuration.timeout = TIMEOUT_MILLISECONDS;
            Configuration.pageLoadTimeout = PAGE_LOAD_TIMEOUT_MILLISECONDS;
            Configuration.pageLoadStrategy = "eager";

            if ("chrome".equalsIgnoreCase(BROWSER)) {
                String rules = AD_HOSTS.stream()
                        .map(host -> "MAP " + host + " 0.0.0.0")
                        .collect(Collectors.joining(", "));
                Configuration.browserCapabilities = new ChromeOptions()
                        .addArguments("--host-resolver-rules=" + rules);
            }

            SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                    .screenshots(true)
                    .savePageSource(false));
            configured = true;
        }
    }
}
