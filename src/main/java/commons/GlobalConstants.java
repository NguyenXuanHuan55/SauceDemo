package commons;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Settings of a run. Each one is read from -Dkey, then from the environment variable KEY, then from project.properties, which holds
 * everything that changes from one project to another.
 */
public final class GlobalConstants {

    private static final Properties PROJECT = projectProperties();

    public static final String BASE_URL = required("baseUrl");
    public static final String BROWSER_LANGUAGE = setting("browserLanguage", "en-US");
    public static final boolean HEADLESS = Boolean.parseBoolean(setting("headless", "false"));

    public static final Duration SHORT_TIMEOUT = seconds("shortTimeout", "3");
    public static final Duration LONG_TIMEOUT = seconds("longTimeout", "15");
    public static final Duration PAGE_LOAD_TIMEOUT = seconds("pageLoadTimeout", "60");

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
        return variable != null && !variable.isBlank() ? variable.trim() : PROJECT.getProperty(key, defaultValue).trim();
    }

    private static String required(String key) {
        String value = setting(key, "");
        if (value.isEmpty()) {
            throw new IllegalStateException("No '" + key + "': set it in src/main/resources/project.properties or with -D" + key);
        }
        return value;
    }

    private static Duration seconds(String key, String defaultValue) {
        return Duration.ofSeconds(Long.parseLong(setting(key, defaultValue)));
    }

    private static Properties projectProperties() {
        Properties properties = new Properties();
        try (InputStream file = GlobalConstants.class.getResourceAsStream("/project.properties")) {
            if (file != null) {
                properties.load(file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read project.properties", e);
        }
        return properties;
    }
}
