package com.automationexercise.tests;

import com.automationexercise.config.TestConfig;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;

/**
 * Common setup for every test class: browser settings, Allure logging,
 * and a fresh browser for each test so the cart never leaks between tests.
 */
public abstract class BaseTest {

    /**
     * The site serves Google ads and a consent pop-up that cover buttons at random.
     * Chrome resolves these hosts to nowhere, so the ads never load.
     */
    private static final List<String> AD_HOSTS = List.of(
            "*.googlesyndication.com",
            "*.doubleclick.net",
            "*.googleadservices.com",
            "*.adtrafficquality.google",
            "fundingchoicesmessages.google.com");

    @BeforeAll
    static void configureBrowser() {
        Configuration.baseUrl = TestConfig.baseUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
        Configuration.browserSize = TestConfig.browserSize();
        Configuration.timeout = TestConfig.timeoutMs();
        Configuration.pageLoadStrategy = "eager";

        if ("chrome".equalsIgnoreCase(Configuration.browser)) {
            String rules = String.join(", ", AD_HOSTS.stream().map(host -> "MAP " + host + " 0.0.0.0").toList());
            Configuration.browserCapabilities = new ChromeOptions().addArguments("--host-resolver-rules=" + rules);
        }

        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(false));
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
}
