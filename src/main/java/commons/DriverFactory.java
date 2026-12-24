package commons;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** Starts a browser with the same window, language and download settings on Chrome, Edge and Firefox. */
final class DriverFactory {

    /** Selenium warns at each start when the browser is newer than its DevTools classes, which these tests do not use. */
    private static final Logger SELENIUM_LOG = Logger.getLogger("org.openqa.selenium");

    static {
        SELENIUM_LOG.setLevel(Level.SEVERE);
    }

    private DriverFactory() {
    }

    static WebDriver create(String browser, Path downloadFolder) {
        WebDriver driver = switch (browser.toLowerCase()) {
            case "chrome" -> new ChromeDriver(withCommonSettings(new ChromeOptions(), downloadFolder));
            case "edge" -> new EdgeDriver(withCommonSettings(new EdgeOptions(), downloadFolder));
            case "firefox" -> new FirefoxDriver(firefoxOptions(downloadFolder));
            default -> throw new IllegalArgumentException("Unknown browser '" + browser + "', use chrome, edge or firefox");
        };
        driver.manage().timeouts().pageLoadTimeout(GlobalConstants.PAGE_LOAD_TIMEOUT);
        return driver;
    }

    private static <T extends ChromiumOptions<T>> T withCommonSettings(T options, Path downloadFolder) {
        Map<String, Object> preferences = new HashMap<>();
        // Test passwords are often on the lists of leaked passwords: without these the browser covers the page with a warning
        preferences.put("credentials_enable_service", false);
        preferences.put("profile.password_manager_enabled", false);
        preferences.put("profile.password_manager_leak_detection", false);
        preferences.put("download.default_directory", downloadFolder.toString());
        preferences.put("download.prompt_for_download", false);
        preferences.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", preferences);

        options.addArguments("--lang=" + GlobalConstants.BROWSER_LANGUAGE, "--window-size=1920,1080", "--disable-search-engine-choice-screen");
        if (GlobalConstants.HEADLESS) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(Path downloadFolder) {
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference("intl.accept_languages", GlobalConstants.BROWSER_LANGUAGE);
        options.addPreference("signon.rememberSignons", false);
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.dir", downloadFolder.toString());
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf");
        options.addPreference("pdfjs.disabled", true);
        options.addArguments("--width=1920", "--height=1080");
        if (GlobalConstants.HEADLESS) {
            options.addArguments("-headless");
        }
        return options;
    }
}
