package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutInformationPage {

    private final Locator firstNameInput;
    private final Locator lastNameInput;
    private final Locator postalCodeInput;
    private final Locator continueButton;

    public CheckoutInformationPage(Page page) {
        firstNameInput = page.getByTestId("firstName");
        lastNameInput = page.getByTestId("lastName");
        postalCodeInput = page.getByTestId("postalCode");
        continueButton = page.getByTestId("continue");
    }

    public void submit(String firstName, String lastName, String postalCode) {
        firstNameInput.fill(firstName);
        lastNameInput.fill(lastName);
        postalCodeInput.fill(postalCode);
        continueButton.click();
    }
}
