package com.scytalys.qa.steps;

import com.scytalys.qa.config.TestConfig;
import com.scytalys.qa.pages.LoginPage;
import com.scytalys.qa.support.BrowserSession;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);

    private final LoginPage loginPage;

    public LoginSteps(BrowserSession session) {
        loginPage = new LoginPage(session.page());
    }

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        log.info("Opening {}", TestConfig.baseUrl());
        loginPage.open(TestConfig.baseUrl());
    }

    @Given("I am logged in as the {string} user")
    public void iAmLoggedInAsTheUser(String userType) {
        iAmOnTheLoginPage();
        iLogInAsTheUser(userType);
    }

    @When("I log in as the {string} user")
    public void iLogInAsTheUser(String userType) {
        String username = TestConfig.username(userType);
        log.info("Logging in as the {} user ({})", userType, username);
        loginPage.login(username, TestConfig.password());
    }

    @Then("I should see the login error {string}")
    public void iShouldSeeTheLoginError(String expectedMessage) {
        log.info("Verifying the login error is '{}'", expectedMessage);
        assertThat(loginPage.errorMessage()).hasText(expectedMessage);
    }
}
