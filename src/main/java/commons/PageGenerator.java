package commons;

import org.openqa.selenium.WebDriver;

/** The one place that creates page objects. */
public final class PageGenerator {

    private PageGenerator() {
    }

    public static <T extends BasePage> T page(Class<T> pageObject, WebDriver driver) {
        try {
            return pageObject.getConstructor(WebDriver.class).newInstance(driver);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(pageObject.getSimpleName() + " needs a public constructor (WebDriver)", e);
        }
    }
}
