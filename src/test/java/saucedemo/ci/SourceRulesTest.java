package saucedemo.ci;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.qameta.allure.Issue;

/** The rules of this project that a review can miss, checked on the source in a second and without a browser. */
public class SourceRulesTest {

    private static final Path MAIN = Path.of("src", "main", "java");
    private static final Path TESTS = Path.of("src", "test", "java");
    private static final Path SUITES = Path.of("src", "test", "resources", "suites");
    private static final Path TEST_CASES = Path.of("docs", "test-cases");
    private static final Path BUG_LIST = Path.of("docs", "bugs", "README.md");

    private static final List<String> LISTENERS =
            List.of("commons.MethodListener", "reportConfigs.TestLogListener", "reportConfigs.AllureListener");

    private static final Pattern PAUSE = Pattern.compile("Thread\\s*\\.\\s*sleep");
    private static final Pattern ELEMENT_SEARCH = Pattern.compile("\\bBy\\.|\\bfindElements?\\(");
    private static final Pattern LOCATOR_TEXT = Pattern.compile("\"(\\[|//|#|\\.[a-z])");
    /** The packages to copy into another project, and what would tie them to this one. */
    private static final List<String> REUSABLE = List.of("commons", "reportConfigs", "utils");
    private static final Pattern THIS_PROJECT =
            Pattern.compile("\\b(pageObjects|pageUIs|pojo)\\b|sauce|\\bshop\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TEST_CASE_ROW = Pattern.compile("^\\| ([A-Z0-9]+-\\d{3}) \\| ([^|]+?) \\|", Pattern.MULTILINE);
    private static final Pattern DESCRIPTION = Pattern.compile("([A-Z0-9]+-\\d{3}) (.+)");

    @Test(description = "Waits are explicit: no Thread.sleep")
    public void noPause() {
        List<Path> sources = Stream.concat(files(MAIN, ".java").stream(), files(TESTS, ".java").stream())
                .filter(file -> !file.endsWith("SourceRulesTest.java"))
                .toList();

        assertNone(matching(sources, PAUSE), "Files with Thread.sleep");
    }

    @Test(description = "Elements are searched in BasePage only")
    public void elementsSearchedInBasePage() {
        List<Path> others = Stream.concat(files(MAIN, ".java").stream(), files(TESTS, ".java").stream())
                .filter(file -> !file.endsWith("BasePage.java") && !file.endsWith("SourceRulesTest.java"))
                .toList();

        assertNone(matching(others, ELEMENT_SEARCH), "Files that search elements themselves");
    }

    @Test(description = "Locators are in the page UI classes, not in the page objects")
    public void noLocatorInPageObjects() {
        List<Path> pageObjects = files(MAIN.resolve("pageObjects"), ".java");

        assertNone(matching(pageObjects, LOCATOR_TEXT), "Page objects with a locator");
    }

    @Test(description = "commons, reportConfigs and utils know nothing about the application, so any project can use them")
    public void sharedPackagesReusable() {
        List<Path> shared = REUSABLE.stream().flatMap(name -> files(MAIN.resolve(name), ".java").stream()).toList();

        assertNone(matching(shared, THIS_PROJECT), "Shared classes that know this project");
    }

    @Test(description = "Every suite has the three listeners: without them a failed soft assertion is reported as passed")
    public void everySuiteHasListeners() {
        List<Path> without = files(SUITES, ".xml").stream()
                .filter(suite -> !LISTENERS.stream().allMatch(listener -> read(suite).contains("class-name=\"" + listener + "\"")))
                .toList();

        assertNone(without, "Suites without a listener");
    }

    @Test(description = "The tests and docs/test-cases have the same test cases, with the same titles")
    public void testCasesDocumented() {
        Map<String, String> documented = new TreeMap<>();
        for (Path file : files(TEST_CASES, ".md")) {
            Matcher row = TEST_CASE_ROW.matcher(read(file));
            while (row.find()) {
                Assert.assertNull(documented.put(row.group(1), row.group(2)), row.group(1) + " is documented twice");
            }
        }

        Map<String, String> automated = new TreeMap<>();
        for (Method test : shopTests()) {
            Matcher description = DESCRIPTION.matcher(test.getAnnotation(Test.class).description());
            Assert.assertTrue(description.matches(), test + " needs a description that starts with its test case id");
            Assert.assertNull(automated.put(description.group(1), description.group(2)), description.group(1) + " is used twice");
        }

        Assert.assertEquals(automated, documented, "Test cases of the tests and of the documents");
    }

    @Test(description = "Every test of a known bug names a bug of docs/bugs")
    public void knownBugsListed() {
        String bugs = read(BUG_LIST);
        for (Method test : shopTests()) {
            boolean knownBug = Arrays.asList(test.getAnnotation(Test.class).groups()).contains("knownBug");
            Issue issue = test.getAnnotation(Issue.class);
            Assert.assertEquals(issue != null, knownBug, test + ": the group knownBug and @Issue go together");
            if (knownBug) {
                Assert.assertTrue(bugs.contains("## " + issue.value() + " "), issue.value() + " is not in " + BUG_LIST);
            }
        }
    }

    private static void assertNone(List<Path> files, String what) {
        Assert.assertTrue(files.isEmpty(), what + ": " + files);
    }

    /** The test methods that open the shop, found from the source files. */
    private static List<Method> shopTests() {
        List<Method> tests = files(TESTS, ".java").stream()
                .map(file -> TESTS.relativize(file).toString().replace(".java", "").replaceAll("[/\\\\]", "."))
                .filter(name -> !name.startsWith("saucedemo.ci."))
                .map(SourceRulesTest::classNamed)
                .flatMap(testClass -> Arrays.stream(testClass.getDeclaredMethods()))
                .filter(method -> method.isAnnotationPresent(Test.class))
                .toList();
        Assert.assertFalse(tests.isEmpty(), "No test found in " + TESTS);
        return tests;
    }

    private static Class<?> classNamed(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<Path> matching(List<Path> files, Pattern pattern) {
        return files.stream().filter(file -> pattern.matcher(read(file)).find()).toList();
    }

    private static List<Path> files(Path folder, String extension) {
        try (Stream<Path> all = Files.walk(folder)) {
            return all.filter(file -> file.toString().endsWith(extension)).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
