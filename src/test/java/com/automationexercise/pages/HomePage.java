package com.automationexercise.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class HomePage extends ProductListPage {

    private final SelenideElement slider = $("#slider-carousel");

    @Step("Open the home page")
    public static HomePage openPage() {
        open("/");
        return new HomePage().shouldBeOpened();
    }

    public HomePage shouldBeOpened() {
        slider.shouldBe(visible);
        return this;
    }

    public boolean isSliderDisplayed() {
        return slider.isDisplayed();
    }
}
