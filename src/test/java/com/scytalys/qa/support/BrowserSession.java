package com.scytalys.qa.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.scytalys.qa.config.TestConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** A browser and page for one scenario. Cucumber's PicoContainer creates one per scenario and shares it. */
public class BrowserSession {

    private static final Logger log = LogManager.getLogger(BrowserSession.class);

    private final Playwright playwright;
    private final Browser browser;
    private final Page page;

    public BrowserSession() {
        playwright = Playwright.create();
        try {
            playwright.selectors().setTestIdAttribute("data-test");
            browser = browserType().launch(new BrowserType.LaunchOptions().setHeadless(TestConfig.headless()));
            page = browser.newPage();
            log.info("Launched {} (headless={})", TestConfig.browser(), TestConfig.headless());
        } catch (RuntimeException e) {
            playwright.close();
            throw e;
        }
    }

    public Page page() {
        return page;
    }

    public byte[] screenshot() {
        return page.screenshot();
    }

    public void close() {
        browser.close();
        playwright.close();
    }

    private BrowserType browserType() {
        return switch (TestConfig.browser().toLowerCase()) {
            case "chromium" -> playwright.chromium();
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '%s'. Use chromium, firefox or webkit.".formatted(TestConfig.browser()));
        };
    }
}
