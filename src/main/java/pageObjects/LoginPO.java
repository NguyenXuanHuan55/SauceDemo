package pageObjects;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.LoginPUI;
import pojo.Account;

public class LoginPO extends SauceBasePage {

    public LoginPO(WebDriver driver) {
        super(driver);
    }

    /** Takes an account, not two texts, so that the password never shows in a step of the report. */
    @Step("Log in as \"{account}\"")
    public void logIn(Account account) {
        type(account.username(), LoginPUI.USERNAME);
        type(account.password(), LoginPUI.PASSWORD);
        click(LoginPUI.LOGIN_BUTTON);
    }

    @Step("Log in as \"{account}\" with the Enter key")
    public void logInWithEnter(Account account) {
        type(account.username(), LoginPUI.USERNAME);
        type(account.password(), LoginPUI.PASSWORD);
        pressEnter(LoginPUI.PASSWORD);
    }

    @Step("Type the password")
    public void typePassword(String password) {
        type(password, LoginPUI.PASSWORD);
    }

    public String passwordFieldType() {
        return attribute("type", LoginPUI.PASSWORD);
    }

    public String errorMessage() {
        return text(LoginPUI.ERROR);
    }

    public boolean isErrorShown() {
        return isShown(LoginPUI.ERROR);
    }

    /** The red cross in each field the shop marks as wrong. */
    public int fieldsMarkedWrong() {
        return count(LoginPUI.FIELD_ERROR_ICON);
    }

    @Step("Close the error message")
    public void closeError() {
        click(LoginPUI.ERROR_CLOSE);
        waitUntilGone(LoginPUI.ERROR);
    }

    public boolean isLoginFormShown() {
        return isShown(LoginPUI.LOGIN_BUTTON);
    }

    public void waitForLoginForm() {
        visible(LoginPUI.LOGIN_BUTTON);
    }
}
