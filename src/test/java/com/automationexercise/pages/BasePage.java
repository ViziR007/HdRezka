package com.automationexercise.pages;

import com.automationexercise.components.Header;
import com.automationexercise.components.LeftSidebar;
import com.codeborne.selenide.WebDriverRunner;

/** What every page has: the header and the left sidebar with filters. */
public abstract class BasePage {

    public Header header() {
        return new Header();
    }

    public LeftSidebar sidebar() {
        return new LeftSidebar();
    }

    public String currentUrl() {
        return WebDriverRunner.url();
    }
}
