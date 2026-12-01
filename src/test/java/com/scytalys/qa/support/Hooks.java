package com.scytalys.qa.support;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    private final BrowserSession session;

    public Hooks(BrowserSession session) {
        this.session = session;
    }

    @Before
    public void logScenarioStart(Scenario scenario) {
        log.info("START scenario '{}'", scenario.getName());
    }

    @After
    public void closeBrowser(Scenario scenario) {
        log.info("END scenario '{}': {}", scenario.getName(), scenario.getStatus());
        try {
            if (scenario.isFailed()) {
                byte[] screenshot = session.screenshot();
                scenario.attach(screenshot, "image/png", "Screenshot on failure");
                saveScreenshot(scenario, screenshot);
            }
        } finally {
            session.close();
        }
    }

    /** Saves the screenshot as test-output/screenshots/<Scenario_name>-<timestamp>.png */
    private void saveScreenshot(Scenario scenario, byte[] screenshot) {
        String name = scenario.getName().replaceAll("[^a-zA-Z0-9_-]+", "_");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        Path file = Path.of("test-output", "screenshots", name + "-" + timestamp + ".png");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, screenshot);
            log.info("Saved screenshot: {}", file);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save " + file, e);
        }
    }
}
