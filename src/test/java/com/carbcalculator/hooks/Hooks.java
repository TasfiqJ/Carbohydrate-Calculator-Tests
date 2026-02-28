package com.carbcalculator.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

// runs before and after each scenario
// sets up the chrome browser and closes it when done
// note: using static driver here works for sequential runs but would need
// to be changed to ThreadLocal<WebDriver> if running scenarios in parallel
public class Hooks {

    private static WebDriver driver;

    // starts a new chrome browser before each test scenario
    // when CI=true (set automatically by GitHub Actions), runs headless
    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        if ("true".equals(System.getenv("CI"))) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }

        driver = new ChromeDriver(options);
    }

    // closes the browser after each scenario
    // also takes a screenshot if the test failed
    @After
    public void tearDown(Scenario scenario) {
        if (driver != null) {
            if (scenario.isFailed()) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", scenario.getName());
            }
            driver.quit();
        }
    }

    // other classes use this to get the browser instance
    public static WebDriver getDriver() {
        return driver;
    }
}
