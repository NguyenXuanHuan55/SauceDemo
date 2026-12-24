package commons;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The generic Selenium actions, each with its own explicit wait. It knows nothing about the
 * application: that is in the page objects.
 *
 * <p>A locator is a string of a page UI class: XPath when it starts with "/" or "(", CSS otherwise. A "%s" in it is filled with
 * the arguments given after the locator.
 */
public abstract class BasePage {

    private static final Logger LOG = LogManager.getLogger(BasePage.class);

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    // ---- Browser ----

    public String currentPath() {
        return driver.getCurrentUrl().replaceFirst("^https?://[^/]+", "");
    }

    public void refresh() {
        driver.navigate().refresh();
    }

    public void goBack() {
        driver.navigate().back();
    }

    public void openPath(String path) {
        LOG.debug("Open {}", path);
        driver.get(GlobalConstants.BASE_URL + path);
    }

    /** Whether a part of the page is out of the screen on the right, so that the user has to scroll sideways. */
    public boolean isWiderThanScreen() {
        return (Boolean) ((JavascriptExecutor) driver)
                .executeScript("const page = document.documentElement; return page.scrollWidth > page.clientWidth");
    }

    /** Closes the message box of the browser and returns its text, an empty text when none opens. */
    protected String closeAlert() {
        try {
            Alert alert = newWait(GlobalConstants.SHORT_TIMEOUT).until(ExpectedConditions.alertIsPresent());
            String message = alert.getText();
            alert.accept();
            return message;
        } catch (TimeoutException e) {
            return "";
        }
    }

    protected void waitForPath(String path) {
        waitUntil(d -> currentPath().equals(path), "the address to be " + path);
    }

    // ---- Actions ----

    protected void click(String locator, Object... args) {
        By by = by(locator, args);
        LOG.debug("Click {}", by);
        // React can redraw the element, or an animation can cover it, between the wait and the click: look for it again
        newWait(GlobalConstants.LONG_TIMEOUT)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementClickInterceptedException.class)
                .until(d -> {
                    WebElement element = ExpectedConditions.elementToBeClickable(by).apply(d);
                    if (element == null) {
                        return false;
                    }
                    element.click();
                    return true;
                });
    }

    protected void type(String text, String locator, Object... args) {
        WebElement field = visible(locator, args);
        LOG.debug("Type {} characters in {}", text.length(), locator);
        field.clear();
        field.sendKeys(text);
    }

    protected void pressEnter(String locator, Object... args) {
        LOG.debug("Press Enter in {}", locator);
        visible(locator, args).sendKeys(Keys.ENTER);
    }

    protected void selectByText(String optionText, String locator, Object... args) {
        LOG.debug("Select '{}' in {}", optionText, locator);
        new Select(visible(locator, args)).selectByVisibleText(optionText);
    }

    protected void scrollTo(String locator, Object... args) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'})", present(locator, args));
    }

    // ---- Reading ----

    protected String text(String locator, Object... args) {
        return visible(locator, args).getText();
    }

    /** The texts of every element found now, an empty list when there is none. */
    protected List<String> texts(String locator, Object... args) {
        return all(locator, args).stream().map(WebElement::getText).toList();
    }

    protected String attribute(String name, String locator, Object... args) {
        return present(locator, args).getDomAttribute(name);
    }

    protected String property(String name, String locator, Object... args) {
        return present(locator, args).getDomProperty(name);
    }

    protected List<String> properties(String name, String locator, Object... args) {
        return all(locator, args).stream().map(element -> element.getDomProperty(name)).toList();
    }

    protected List<String> optionsOf(String locator, Object... args) {
        return new Select(visible(locator, args)).getOptions().stream().map(WebElement::getText).toList();
    }

    protected int count(String locator, Object... args) {
        return all(locator, args).size();
    }

    /** Whether the element is on screen now, without waiting for it. */
    protected boolean isShown(String locator, Object... args) {
        try {
            return driver.findElement(by(locator, args)).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /** Whether the element comes on screen within a short time. */
    protected boolean appears(String locator, Object... args) {
        try {
            newWait(GlobalConstants.SHORT_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(by(locator, args)));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---- Waits ----

    protected WebElement visible(String locator, Object... args) {
        return newWait(GlobalConstants.LONG_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(by(locator, args)));
    }

    /** Waits until the same element has been in the page for a time, whether it is on screen or not. */
    protected void waitUntilPresentFor(Duration time, String locator, Object... args) {
        WebElement[] known = new WebElement[1];
        long[] since = new long[1];
        waitUntil(d -> {
            WebElement now = present(locator, args);
            if (!now.equals(known[0])) {
                known[0] = now;
                since[0] = System.nanoTime();
            }
            return System.nanoTime() - since[0] >= time.toNanos();
        }, locator + " to be in the page for " + time.toMillis() + " ms");
    }

    protected void waitUntilGone(String locator, Object... args) {
        newWait(GlobalConstants.LONG_TIMEOUT).until(ExpectedConditions.invisibilityOfElementLocated(by(locator, args)));
    }

    /** Waits for the end of an animation: the element is at the same place on two looks in a row. */
    protected void waitUntilStill(String locator, Object... args) {
        Rectangle[] previous = new Rectangle[1];
        waitUntil(d -> {
            Rectangle now = visible(locator, args).getRect();
            boolean still = now.equals(previous[0]);
            previous[0] = now;
            return still;
        }, locator + " to stop moving");
    }

    protected void waitUntil(Function<WebDriver, Boolean> condition, String description) {
        newWait(GlobalConstants.LONG_TIMEOUT)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Waited for " + description)
                .until(condition);
    }

    private WebElement present(String locator, Object... args) {
        return newWait(GlobalConstants.LONG_TIMEOUT).until(ExpectedConditions.presenceOfElementLocated(by(locator, args)));
    }

    private List<WebElement> all(String locator, Object... args) {
        return driver.findElements(by(locator, args));
    }

    private WebDriverWait newWait(Duration timeout) {
        return new WebDriverWait(driver, timeout, Duration.ofMillis(200));
    }

    private static By by(String locator, Object... args) {
        String filled = args.length == 0 ? locator : String.format(locator, args);
        return filled.startsWith("/") || filled.startsWith("(") ? By.xpath(filled) : By.cssSelector(filled);
    }
}
