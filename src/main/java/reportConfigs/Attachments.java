package reportConfigs;

import java.io.ByteArrayInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import io.qameta.allure.Allure;

/** What a test adds to its Allure report. */
public final class Attachments {

    private static final Logger LOG = LogManager.getLogger(Attachments.class);

    private Attachments() {
    }

    public static void screenshot(WebDriver driver, String name) {
        if (driver == null) {
            return;
        }
        try {
            picture(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES), name);
        } catch (WebDriverException e) {
            // A missing picture must not hide the failure it was taken for
            LOG.warn("No screenshot '{}': {}", name, e.getMessage());
        }
    }

    public static void picture(byte[] png, String name) {
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
    }
}
