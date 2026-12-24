package saucedemo;

import commons.BaseTest;
import io.qameta.allure.Step;
import pageObjects.LoginPO;
import pojo.Account;

/** Parent of the tests of the shop: what they share beyond a browser. */
public abstract class ShopTest extends BaseTest {

    @Step("Log in as {account} and land on the products page")
    protected void logInAs(Account account) {
        LoginPO login = page(LoginPO.class);
        login.logIn(account);
        login.waitForPageTitle("Products");
    }
}
