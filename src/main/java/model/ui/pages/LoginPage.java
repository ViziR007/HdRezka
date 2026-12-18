package model.ui.pages;

import com.codeborne.selenide.SelenideElement;
import driver.baseclass.BaseClass;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;
import static params.UrlParams.LOGIN_PAGE;

/** "/login": the "Login to your account" form. */
public class LoginPage extends BaseClass {

    // data-qa attributes are put there for tests, so they survive design changes: the best locators.
    private final SelenideElement emailField = $(By.xpath("//input[@data-qa='login-email']"));
    private final SelenideElement passwordField = $(By.xpath("//input[@data-qa='login-password']"));
    private final SelenideElement loginBtn = $(By.xpath("//button[@data-qa='login-button']"));

    public void openLoginPage() {
        openPage(LOGIN_PAGE);
    }

    public void logIn(String email, String password) {
        setValueToVisibleElement(emailField, email);
        setValueToVisibleElement(passwordField, password);
        clickOnVisibleElement(loginBtn);
    }
}
