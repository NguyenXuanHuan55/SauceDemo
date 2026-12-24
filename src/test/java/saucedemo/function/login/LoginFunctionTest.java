package saucedemo.function.login;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import pageObjects.LoginPO;
import pageObjects.MenuPO;
import pojo.Account;
import saucedemo.ShopTest;

@Epic("Account")
@Feature("Login")
public class LoginFunctionTest extends ShopTest {

    private static final String WRONG_ACCOUNT = "Epic sadface: Username and password do not match any user in this service";

    private LoginPO login;

    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        login = page(LoginPO.class);
    }

    @DataProvider
    public Object[][] acceptedAccounts() {
        return new Object[][] {{Account.STANDARD}, {Account.PROBLEM}, {Account.PERFORMANCE_GLITCH}, {Account.ERROR}, {Account.VISUAL}};
    }

    @Severity(SeverityLevel.BLOCKER)
    @Test(description = "LG-001 An accepted account logs in and sees the products", dataProvider = "acceptedAccounts", groups = "smoke")
    public void acceptedAccountLogsIn(Account account) {
        login.logIn(account);

        login.waitForPageTitle("Products");
        verifyEquals(login.currentPath(), "/inventory.html", "Address after the login");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "LG-002 A locked out account is refused with the reason", groups = "smoke")
    public void lockedOutAccountRefused() {
        login.logIn(Account.LOCKED_OUT);

        verifyRefusedWith("Epic sadface: Sorry, this user has been locked out.");
    }

    @DataProvider
    public Object[][] wrongAccounts() {
        String username = Account.STANDARD.username();
        String password = Account.STANDARD.password();
        return new Object[][] {
                {"wrong password", new Account(username, password + "1")},
                {"unknown username", new Account("nobody", password)},
                {"username in capitals", new Account(username.toUpperCase(), password)},
                {"password in capitals", new Account(username, password.toUpperCase())},
                {"space after the username", new Account(username + " ", password)},
                {"SQL injection", new Account("' OR '1'='1", "' OR '1'='1")}};
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "LG-003 A wrong account is refused, without saying which part is wrong", dataProvider = "wrongAccounts")
    public void wrongAccountRefused(String wrongPart, Account account) {
        login.logIn(account);

        verifyRefusedWith(WRONG_ACCOUNT);
    }

    @DataProvider
    public Object[][] missingFields() {
        return new Object[][] {
                {"both empty", new Account("", ""), "Epic sadface: Username is required"},
                {"no username", new Account("", Account.STANDARD.password()), "Epic sadface: Username is required"},
                {"no password", new Account(Account.STANDARD.username(), ""), "Epic sadface: Password is required"}};
    }

    @Test(description = "LG-004 The username and the password are required", dataProvider = "missingFields")
    public void missingFieldNamed(String missing, Account account, String message) {
        login.logIn(account);

        verifyRefusedWith(message);
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "LG-005 The error message and the marks of the fields go away when it is closed")
    public void errorClosed() {
        login.logIn(new Account("", ""));
        verifyEquals(login.fieldsMarkedWrong(), 2, "Fields marked wrong");

        login.closeError();

        verifyFalse(login.isErrorShown(), "The error message is gone");
        verifyEquals(login.fieldsMarkedWrong(), 0, "Fields marked wrong after closing the message");
    }

    @Test(description = "LG-006 The password is not readable while it is typed")
    public void passwordHidden() {
        login.typePassword("any text");

        verifyEquals(login.passwordFieldType(), "password", "Type of the password field");
    }

    @DataProvider
    public Object[][] protectedPages() {
        return new Object[][] {{"/inventory.html"}, {"/inventory-item.html"}, {"/cart.html"}, {"/checkout-step-one.html"},
                {"/checkout-step-two.html"}, {"/checkout-complete.html"}};
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "LG-007 A page opened by its address without a login asks to log in", dataProvider = "protectedPages")
    public void pageNeedsLogin(String path) {
        login.openPath(path);

        verifyRefusedWith("Epic sadface: You can only access '" + path + "' when you are logged in.");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "LG-008 After the logout the shop is closed, also with the Back button", groups = "smoke")
    public void logoutEndsSession() {
        logInAs(Account.STANDARD);

        page(MenuPO.class).logOut();
        login.waitForLoginForm();
        login.goBack();

        verifyRefusedWith("Epic sadface: You can only access '/inventory.html' when you are logged in.");
    }

    @Test(description = "LG-009 The login is kept when the page is refreshed")
    public void loginKeptOnRefresh() {
        logInAs(Account.STANDARD);

        login.refresh();

        login.waitForPageTitle("Products");
        verifyFalse(login.isLoginFormShown(), "The login form is not shown again");
    }

    @Test(description = "LG-010 A session that has ended asks to log in again")
    public void endedSessionAsksLogin() {
        logInAs(Account.STANDARD);

        driver.manage().deleteAllCookies();
        login.refresh();

        verifyRefusedWith("Epic sadface: You can only access '/inventory.html' when you are logged in.");
    }

    @Test(description = "LG-011 The Enter key logs in like the button")
    public void enterLogsIn() {
        login.logInWithEnter(Account.STANDARD);

        login.waitForPageTitle("Products");
        verifyEquals(login.currentPath(), "/inventory.html", "Address after the login");
    }

    private void verifyRefusedWith(String message) {
        verifyEquals(login.errorMessage(), message, "Error message");
        verifyTrue(login.isLoginFormShown(), "The login form is still shown");
    }
}
