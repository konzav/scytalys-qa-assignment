package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutOverviewPage {

    private final Locator finishButton;

    public CheckoutOverviewPage(Page page) {
        finishButton = page.getByTestId("finish");
    }

    public void finish() {
        finishButton.click();
    }
}
