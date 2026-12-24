# SauceDemo

UI test automation of [Sauce Demo](https://www.saucedemo.com), a public online shop made for test practice.

**Built with** Java 21, Selenium 4, TestNG, Maven, Allure, Log4j 2, Jackson.

**Work in progress.** The login is covered: [11 test cases](docs/test-cases/login.md). The products, the cart and the checkout come next.

## Run it

A JDK 21 or newer and a browser are enough: the Maven wrapper gets Maven, Selenium gets the driver. On Windows use `mvnw.cmd`.

```bash
./mvnw clean test -Dsuite=src/test/resources/suites/login.xml                                     # Chrome
./mvnw clean test -Dsuite=src/test/resources/suites/login.xml -Dheadless=true -Dbrowser=firefox   # chrome, edge or firefox
```

In PowerShell put quotes around each option: `"-Dheadless=true"`.

The results are in `allure-results`; with the [Allure command line](https://allurereport.org/docs/install/) `allure serve allure-results`
opens the report. The log is `logs/automation.log`.

## How it is built

```
src/main/java
  commons         BasePage (Selenium actions and waits), BaseTest (browser, clean session, soft assertions), listeners (*)
  pageUIs         locators only
  pageObjects     what a user does on each page, one Allure step per action
  pojo            test data as Java records
  reportConfigs   Allure environment, screenshots, log of the tests (*)
  utils           test data in JSON (*)
src/main/resources
  project.properties   address of the site, timeouts, language
src/test/java/saucedemo
  ShopTest        what the tests of the shop share: the login
  function        tests by feature
src/test/resources/suites
testData/jsonData
docs/test-cases
```

(*) These three packages know nothing about this shop. To test another site, copy them with `pom.xml` and `src/main/resources`, and change
`project.properties`.

## About

Written with [Claude Code](https://claude.com/claude-code) as an assistant.
