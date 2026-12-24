package commons;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import io.qameta.allure.Step;
import reportConfigs.Attachments;

/**
 * Parent of every test class that needs a browser: one browser per class, and a clean session before each test so that no test
 * depends on another one. What is particular to the application, such as its login, belongs to a class of the tests that extends it.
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

    /** Empties what the application keeps in the browser: the cookies and both storages. */
    @BeforeMethod(alwaysRun = true)
    public void startFromCleanSession() {
        driver.get(GlobalConstants.BASE_URL);
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear()");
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

    /** Shows the pages on a screen of 390 x 844, until {@link #leavePhoneScreen()}. Firefox has no window that narrow. */
    @Step("Use the screen of a phone")
    protected void usePhoneScreen() {
        if (!(driver instanceof ChromiumDriver chromium)) {
            throw new SkipException("The screen of a phone needs Chrome or Edge");
        }
        chromium.executeCdpCommand("Emulation.setDeviceMetricsOverride",
                Map.of("width", 390, "height", 844, "deviceScaleFactor", 1, "mobile", true));
        driver.navigate().refresh();
    }

    protected void leavePhoneScreen() {
        if (driver instanceof ChromiumDriver chromium) {
            chromium.executeCdpCommand("Emulation.clearDeviceMetricsOverride", Map.of());
        }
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

    /** For a bug that is not on the page, in a downloaded file for example. */
    protected void attachBugEvidence(String bug, byte[] picture) {
        Attachments.picture(picture, bug + " evidence");
    }
}
