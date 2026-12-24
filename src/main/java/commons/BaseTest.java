package commons;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import io.qameta.allure.Step;
import pageObjects.LoginPO;
import pojo.Account;
import reportConfigs.Attachments;

/**
 * Parent of every test class that needs the shop: one browser per class, and a clean session before each test so that no test
 * depends on another one.
 */
public abstract class BaseTest {

    private static final Logger LOG = LogManager.getLogger(BaseTest.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    protected WebDriver driver;
    protected Path downloadFolder;

    /** The browser of the test running on this thread, null when it has none (unit tests). */
    static WebDriver currentDriver() {
        return DRIVER.get();
    }

    @BeforeClass(alwaysRun = true)
    @Parameters("browser")
    public void openBrowser(@Optional("chrome") String suiteBrowser) throws Exception {
        String browser = GlobalConstants.browserOr(suiteBrowser);
        downloadFolder = Files.createDirectories(GlobalConstants.DOWNLOADS.resolve(browser + "-" + UUID.randomUUID()));
        LOG.info("{} opens {}", getClass().getSimpleName(), browser);
        driver = DriverFactory.create(browser, downloadFolder);
        DRIVER.set(driver);
    }

    /** The shop keeps the login in a cookie and the cart in the local storage: both are emptied. */
    @BeforeMethod(alwaysRun = true)
    public void startFromCleanSession() {
        driver.get(GlobalConstants.BASE_URL);
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear()");
        driver.get(GlobalConstants.BASE_URL);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        DRIVER.remove();
        if (driver != null) {
            driver.quit();
        }
    }

    protected <T extends BasePage> T page(Class<T> pageObject) {
        return PageGenerator.page(pageObject, driver);
    }

    @Step("Log in as {account} and land on the products page")
    protected void logInAs(Account account) {
        LoginPO login = page(LoginPO.class);
        login.logIn(account);
        login.waitForPageTitle("Products");
    }

    // ---- Soft assertions: the test goes on after a failure and reports all of them at its end ----

    protected void verifyEquals(Object actual, Object expected, String what) {
        verify(() -> Assert.assertEquals(actual, expected, what));
    }

    protected void verifyTrue(boolean condition, String what) {
        verify(() -> Assert.assertTrue(condition, what));
    }

    protected void verifyFalse(boolean condition, String what) {
        verify(() -> Assert.assertFalse(condition, what));
    }

    private void verify(Runnable assertion) {
        try {
            assertion.run();
        } catch (AssertionError failure) {
            LOG.error("Verification failed: {}", failure.getMessage());
            VerificationFailures.add(failure);
            Attachments.screenshot(driver, "Verification failed: " + failure.getMessage());
        }
    }

    /** For the test of a known bug: the picture that shows it, taken at the moment it is visible. */
    protected void attachBugEvidence(String bug) {
        Attachments.screenshot(driver, bug + " evidence");
    }
}
