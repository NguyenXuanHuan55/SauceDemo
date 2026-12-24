package commons;

import java.nio.file.Path;
import java.time.Duration;

/** Settings of a run. Each one is read from -Dkey, then from the environment variable KEY, then from its default. */
public final class GlobalConstants {

    public static final String BASE_URL = setting("baseUrl", "https://www.saucedemo.com");
    public static final boolean HEADLESS = Boolean.parseBoolean(setting("headless", "false"));

    public static final Duration SHORT_TIMEOUT = Duration.ofSeconds(3);
    /** performance_glitch_user blocks the page for 5 seconds, so the normal wait is longer than that. */
    public static final Duration LONG_TIMEOUT = Duration.ofSeconds(15);
    public static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(60);

    public static final Path TEST_DATA = Path.of("testData", "jsonData");
    public static final Path ALLURE_RESULTS = Path.of(setting("allure.results.directory", "allure-results"));
    public static final Path DOWNLOADS = Path.of("target", "downloads").toAbsolutePath();

    private GlobalConstants() {
    }

    /** The browser of the suite parameter, unless the run asks for another one with -Dbrowser or BROWSER. */
    public static String browserOr(String suiteBrowser) {
        return setting("browser", suiteBrowser);
    }

    private static String setting(String key, String defaultValue) {
        String property = System.getProperty(key);
        if (property != null && !property.isBlank()) {
            return property.trim();
        }
        String variable = System.getenv(key.toUpperCase());
        return variable != null && !variable.isBlank() ? variable.trim() : defaultValue;
    }
}
