Feature: Login flow

    Scenario: Locked out user cannot log in
        Given I am on the login page
        When I log in as the "locked" user
        Then I should see the login error "Epic sadface: Sorry, this user has been locked out."