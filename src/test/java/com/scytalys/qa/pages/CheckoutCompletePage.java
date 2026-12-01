package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutCompletePage {

    private final Locator confirmationHeader;

    public CheckoutCompletePage(Page page) {
        confirmationHeader = page.getByTestId("complete-header");
    }

    public Locator confirmationHeader() {
        return confirmationHeader;
    }
}
