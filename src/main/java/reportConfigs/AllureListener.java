package reportConfigs;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.testng.ISuite;
import org.testng.ISuiteListener;

import commons.GlobalConstants;

/** Gives the Allure report its Environment box and its failure categories. */
public class AllureListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        try (InputStream categories = AllureListener.class.getResourceAsStream("/categories.json")) {
            Files.createDirectories(GlobalConstants.ALLURE_RESULTS);
            Files.copy(categories, GlobalConstants.ALLURE_RESULTS.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
            Files.write(GlobalConstants.ALLURE_RESULTS.resolve("environment.properties"), List.of(
                    "Suite=" + suite.getName(),
                    "Site=" + GlobalConstants.BASE_URL,
                    "Browser=" + GlobalConstants.browserOr("chrome, unless the suite names another one"),
                    "Headless=" + GlobalConstants.HEADLESS,
                    "OS=" + System.getProperty("os.name"),
                    "Java=" + System.getProperty("java.version")));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write the Allure environment", e);
        }
    }
}
