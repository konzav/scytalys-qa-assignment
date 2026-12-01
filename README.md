# SauceDemo end-to-end tests

Automated end-to-end tests for [SauceDemo](https://www.saucedemo.com/) (SCYTALYS QA Engineer assignment),
written with Java, Playwright, Cucumber and JUnit.

**What is tested**

| Feature | Scenario |
|---|---|
| `purchase.feature` | Log in as `standard_user`, check the 6 products, sort by price (low to high), check the cheapest is first, add the two cheapest, check the cart badge shows `2`, check the cart contents (names and prices), check out and verify "Thank you for your order!" |
| `login.feature` | `locked_out_user` cannot log in and sees the error message (bonus negative test) |

## Setup and run

Requirements: JDK 17+ and Maven 3.9+ (Playwright downloads its browsers on the first run).

```bash
git clone git@github.com:konzav/scytalys-qa-assignment.git
cd scytalys-qa-assignment
mvn test
```

Settings can be changed per run with `-D` options (or environment variables, e.g. `BROWSER=firefox`):

| Option | Default | Example |
|---|---|---|
| `browser` | `chromium` | `-Dbrowser=firefox` (`chromium`, `firefox`, `webkit`) |
| `headless` | `true` | `-Dheadless=false` to watch the browser |
| `base.url` | `https://www.saucedemo.com` | `-Dbase.url=https://...` |
| `user.standard`, `user.locked` | `standard_user`, `locked_out_user` | `-Duser.standard=problem_user` |
| `password` | `secret_sauce` | `-Dpassword=...` |

Run one feature or scenario by tag or name: `mvn test -Dcucumber.filter.name="Locked out"`.

Steps log what they do (Log4j2) to the console and to `test-output/logs/test-<timestamp>.log`, one file per run;
the folder is git-ignored and is not deleted by `mvn clean`. Change the level with `-Dlog.level=debug|warn`.

The Cucumber report is written to `target/cucumber-reports/cucumber.html`. For a failed scenario it includes
a screenshot of the page at the moment of failure, which is also saved to
`test-output/screenshots/<Scenario_name>-<timestamp>.png`.

A GitHub Actions workflow (`.github/workflows/ci.yml`) runs the tests on every push, on pull requests to `main`, and on demand
(Actions tab > Run workflow). It uploads the Cucumber report, logs and failure screenshots as the `test-results` artifact.

## Project structure

```
src/test
├── java/com/scytalys/qa
│   ├── RunCucumberTest.java        JUnit entry point
│   ├── config/TestConfig.java      settings: system property > environment variable > default
│   ├── model/Product.java          name and price of a product
│   ├── pages/                      page objects: locators and user actions, no assertions;
│   │                               ProductList is the product-rows component shared by the inventory page and the cart
│   ├── steps/                      Cucumber step definitions: call page objects, make the assertions and log what they do
│   └── support/                    BrowserSession (browser per scenario) and Hooks (close it, screenshot on failure)
└── resources
    ├── features/                   the scenarios
    ├── junit-platform.properties   Cucumber configuration
    └── log4j2.xml                  logging configuration
```

Flow: feature file -> step definitions -> page objects -> Playwright. Each scenario gets its own browser,
so scenarios do not depend on each other.

## Tech choices and assumptions

- **Playwright** waits for elements automatically, so there are no `sleep`s, and its assertions retry until they pass or time out.
- **Cucumber** keeps the scenarios readable and separate from the code that drives the browser.
  The purchase flow is written as one journey (one Given, one When, one Then), with the verifications from the task as
  `And` checkpoint steps, so a failure points at the exact step that broke.
- **Page objects** hold the locators (SauceDemo's `data-test` attributes) and one method per user action.
- **Expected values come from the page**: "cheapest" is the lowest price actually shown, and the cart is compared with the products actually added, so nothing is hard-coded.
- The credentials are SauceDemo's public demo accounts; they are defaults in `TestConfig` and can be overridden.
- Assumed that the test data (6 products, prices) of the demo site is stable.
