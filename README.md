# SauceDemo

[![Tests](https://github.com/NguyenXuanHuan55/SauceDemo/actions/workflows/tests.yml/badge.svg)](https://github.com/NguyenXuanHuan55/SauceDemo/actions/workflows/tests.yml)

UI test automation of [Sauce Demo](https://www.saucedemo.com), a public online shop made for test practice.

- **70 test cases**, from the login to the PDF receipt of an order:
  [Excel workbook](docs/test-cases/SauceDemo_TestCases.xlsx) with the rules, the coverage and the assumptions, or [pages](docs/test-cases)
- **19 bugs** with steps, pictures and an automated test each, 10 of them for every user:
  [Excel workbook](docs/bugs/SauceDemo_BugList.xlsx) or [page](docs/bugs/README.md)
- **Allure report** of the last run: https://nguyenxuanhuan55.github.io/SauceDemo/ ([known bugs](https://nguyenxuanhuan55.github.io/SauceDemo/known-bugs/))

**Built with** Java 21, Selenium 4, TestNG, Maven, Allure, Log4j 2, Jackson, PDFBox, GitHub Actions.

## Run it

A JDK 21 or newer and a browser are enough: the Maven wrapper gets Maven, Selenium gets the driver. On Windows use `mvnw.cmd`.

```bash
./mvnw clean test                                                               # regression on Chrome, about a minute
./mvnw clean test -Dheadless=true -Dbrowser=firefox                             # chrome, edge or firefox (Firefox skips the phone test)
./mvnw clean test -Dsuite=src/test/resources/suites/checkout.xml                # one feature
./mvnw clean test -Dlog.level=DEBUG                                             # logs every click
```

In PowerShell put quotes around each option: `"-Dheadless=true"`.

| Suite | What it runs |
|---|---|
| `regression.xml` | Every test that must pass, 4 browsers at a time (default) |
| `login`, `inventory`, `cart`, `checkout`, `menu`, `catalog` | One feature |
| `cross-browser.xml` | The smoke tests on Chrome, Edge and Firefox side by side |
| `knownBugs.xml` | The tests of the open bugs, which fail until the bug is fixed |
| `ci/unit.xml` | Rules of the source code, without a browser |

The results are in `allure-results`; with the [Allure command line](https://allurereport.org/docs/install/) `allure serve allure-results`
opens the report. The log is `logs/automation.log`.

## How it is built

```
src/main/java
  commons         BasePage (Selenium actions and waits), BaseTest (browser, clean session, soft assertions), listeners (*)
  pageUIs         locators only
  pageObjects     what a user does on each page, one Allure step per action
  pojo            Product, Account, Customer, OrderTotals
  reportConfigs   Allure environment, screenshots, log of the tests (*)
  utils           test data in JSON, PDF reading (*)
src/main/resources
  project.properties   address of the site, timeouts, language
src/test/java/saucedemo
  ShopTest        what the tests of the shop share: the login
  function        tests by feature
  e2e             the way of a customer through the whole shop
  ci              rules of the source code
src/test/resources/suites
testData/jsonData
docs              test cases and bugs, in Excel and in Markdown
docs/generator    builds both from the tests: python docs/generator/build.py
```

(*) These three packages know nothing about this shop. To test another site, copy them with `pom.xml` and `src/main/resources`, and change
`project.properties`. A test of the source rules keeps them that way.

**Choices worth a word**

- **Tests do not depend on each other.** A class keeps one browser, and each test starts from an empty session and an empty cart, so
  the classes run in parallel.
- **No pause.** Every action waits for what it needs. The Dynamic Catalog pages (spinner, lazy load, slider) and
  `performance_glitch_user`, which blocks the page for 5 seconds, are read this way.
- **Expected results come from outside the page.** Products come from a JSON file and the totals are computed with `BigDecimal`: this is
  what catches BUG-002, where the shop shows `$59.980000000000004`.
- **A flaky test gets a cause, not a retry.** The menu stayed closed about once in 270 clicks: it hides itself half a second after the
  page opens, and a click at that moment is lost. The test now waits for that moment to pass (`MenuPO.open`).
- **Soft assertions.** A test reports every wrong value at once, with a picture of each.
- **A bug does not turn the build red, and it is not hidden.** Its test asserts the right behaviour in a suite of its own, and joins the
  regression when the bug is fixed.
- **Rules are tests.** `SourceRulesTest` fails when someone adds a `Thread.sleep`, puts a locator in a page object, or leaves a test
  case out of the documents.

## Continuous integration

[tests.yml](.github/workflows/tests.yml) runs the source rules, the regression and the known bugs on each push, adds the three browsers every
night, and publishes the Allure report on GitHub Pages.

## About

Written with [Claude Code](https://claude.com/claude-code) as an assistant.
