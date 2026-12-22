# Demo Web Shop – UI and API Test Automation

[![UI tests](https://github.com/AlexMoldoRo/DemoWebShopTestProject/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/AlexMoldoRo/DemoWebShopTestProject/actions/workflows/tests.yml)

Automated UI and API tests for [Demo Web Shop](https://demowebshop.tricentis.com/), a sample e-commerce
application published by Tricentis for test automation practice.

The project covers the main customer journeys of an online shop (registration, login, search,
catalogue, cart, wishlist and checkout) with **61 test cases**: **37 UI tests** written with
**Java, Selenium WebDriver and TestNG**, using the **Page Object Model**, and **24 API tests**
written with **REST Assured**.

## Tech stack

| Area | Tool |
|---|---|
| Language | Java 25 (LTS) |
| Browser automation | Selenium WebDriver 4.45 |
| API testing | REST Assured 6.3 |
| Test runner | TestNG 7.12 |
| Build | Maven |
| Reporting | ChainTest (HTML report with screenshots of failed tests) |
| Logging | Log4j 2 (one log file per test, merged at the end of the run) |
| CI | GitHub Actions (headless Chrome) |

## Test coverage

The test cases, with steps, test data and expected results, are in
[`docs/TestCases.xlsx`](docs/TestCases.xlsx).

| Module | Test cases | Test class |
|---|---|---|
| Register | TC_REG_01 – TC_REG_06 | `RegisterTest` |
| Login | TC_LOG_01 – TC_LOG_04 | `LoginTest` |
| Search | TC_SRC_01 – TC_SRC_05 | `SearchTest` |
| Catalogue | TC_CAT_01 – TC_CAT_07 | `CatalogueTest` |
| Cart | TC_CRT_01 – TC_CRT_06 | `CartTest` |
| Wishlist | TC_WSH_01 – TC_WSH_03 | `WishlistTest` |
| Checkout | TC_CHK_01 – TC_CHK_06 | `CheckoutTest` |
| API – search | TC_API_01 – TC_API_04 | `SearchApiTest` |
| API – cart | TC_API_05 – TC_API_15, TC_API_24 | `CartApiTest` |
| API – wishlist | TC_API_16 – TC_API_17 | `WishlistApiTest` |
| API – newsletter and poll | TC_API_18 – TC_API_20 | `CommunityApiTest` |
| API – checkout | TC_API_21 – TC_API_23 | `CheckoutApiTest` |

Positive and negative scenarios are covered: valid flows, field validation, wrong credentials,
empty and short search terms, invalid quantities, terms of service not accepted, and order totals.

## Project structure

```
src/test/java
├── api               API client (all paths and parameters) and API response
├── configutility     reads GeneralConfiguration.xml (base URL, browser, headless, wait time)
├── flows             shared multi-page steps used as preconditions (register a user, fill the cart)
├── helpermethods     Selenium actions wrapped with explicit waits; unique test data
├── logger            Log4j wrapper: one log file per test
├── objectdata        test data objects, filled from the XML files
├── pages             page objects (one class per page or page component)
├── shareddata        TestBasePage: new browser before each UI test, screenshot on failure
│   │                 ApiTestBase: new API client before each API test, no browser
│   └── browser       browser factory: Chrome, Edge, Firefox
├── tests             UI test classes (one per module)
│   └── api           API test classes
└── xmlreader         loads the XML test data into objects
src/test/resources
├── GeneralConfiguration.xml
├── testData/         XML test data: one file per UI module, ApiData.xml for the API tests
├── log4j2.xml
└── chaintest.properties
Suites/
├── SmokeSuite.xml        13 key tests: 8 UI, 5 API (TestNG group "smoke")
├── ApiSuite.xml          the 24 API tests, without a browser
└── RegressionSuite.xml   all 61 tests
docs/TestCases.xlsx       test case specification
```

## Design choices

- **Page Object Model with a `BasePage` parent.** Every page object gets the driver, the helper
  methods and `PageFactory` initialisation from one place. Components that appear on several
  pages (`HeaderPage`, `NotificationBar`) have their own classes.
- **Pages act, tests assert.** Page objects return values; the checks of each test are in the test
  classes. Steps that many tests need (register a user, add a product to the cart) are written once
  in `ShopFlows`.
- **No `Thread.sleep`.** Every action waits explicitly for its element. Background (AJAX) loading
  in the one-page checkout is detected through the shop's own loading flag.
- **Independent tests.** Each test opens a new browser and creates the data it needs: a new
  account with a generated `@example.com` email, a new cart. No test depends on another or on an
  existing account.
- **Test data outside the code.** Inputs and expected messages are in XML files, so a changed
  text on the site is fixed in the data, not in the tests. Every test loads its own copy of a data
  set, so changing it (for example setting a generated email) cannot affect another test.
- **Locators chosen for stability.** `id` where the site has one, then CSS classes; XPath is used
  where an element has to be found by its text (a category, a product row in the cart).
- **Parallel execution.** The regression suite runs 5 test classes in parallel, the smoke suite 2, and
  the API suite 4 test methods. The WebDriver and the API client are kept in a `ThreadLocal`, so
  every thread has its own.
- **API tests without a browser.** Demo Web Shop has no public API; the tests call the JSON endpoints
  used by its own pages. The shop answers with status 200 even when it refuses a request, so the
  tests check the content of the answer, not only the status.
- **Retries that do not hide problems.** An API test runs once more only if the shop could not be
  reached (connection error, timeout, status 502, 503 or 504). A wrong answer fails immediately.
  Every retry is written in the log, and the first attempt is reported as skipped.

## Running the tests

Requirements: JDK 25 or newer, Maven, and Chrome (or Edge / Firefox; not needed for the API suite). Selenium Manager downloads
the browser driver automatically.

**From IntelliJ IDEA:** right-click `Suites/RegressionSuite.xml` (or `SmokeSuite.xml`, `ApiSuite.xml`) and choose
**Run**. A single test class or method can be run from its green arrow.

**From the command line:**

```bash
mvn test                                        # regression suite, Chrome, visible browser
mvn test -DsuiteFile=Suites/SmokeSuite.xml      # smoke suite
mvn test -DsuiteFile=Suites/ApiSuite.xml        # API tests only, no browser
mvn test -Dbrowser=edge                         # chrome | edge | firefox
mvn test -Dheadless=true                        # no browser window
```

The defaults are set in `src/test/resources/GeneralConfiguration.xml`; the `-D` options override them.

## Results

After a run, everything is in the `target` folder:

| What | Where |
|---|---|
| HTML report (screenshot, or API request and response, of failed tests) | `target/chaintest/Index.html` |
| Screenshots of failed tests | `target/screenshots/<TestClass>.<testMethod>.png` |
| Log of each test | `target/logs/suite/<TestClass>.<testMethod>.log` |
| All logs in one file | `target/logs/RegressionLogs.log` |

## Continuous integration

`.github/workflows/tests.yml` runs on GitHub Actions with headless Chrome:

- every push and pull request runs the **smoke suite**;
- the **regression suite** or the **API suite** is started by hand from the Actions tab (*UI tests > Run workflow*).

The report, logs and screenshots of each run can be downloaded from the run page (artifact
`test-results`).

## Notes

- The checkout tests place real orders on the demo shop, paid "Cash On Delivery", with invented
  names and addresses. A full regression run places 3 orders; the smoke suite places 1. The API tests
  place none.
- Demo Web Shop is a public test site, so its content (products, prices, texts) can change.
  The UI tests read prices from the page instead of hard-coding them, to keep that risk low.
- The JSON endpoints are internal to the shop and can change without notice. Their paths are only in
  `ShopApiClient`; the ids and expected messages are in `ApiData.xml`.
