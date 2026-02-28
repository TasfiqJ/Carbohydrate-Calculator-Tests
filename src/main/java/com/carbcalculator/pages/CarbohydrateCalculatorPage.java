package com.carbcalculator.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Page Object Model class for the Carbohydrate Calculator page
// keeps all the locators and page interactions in one place
public class CarbohydrateCalculatorPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String PAGE_URL = "https://www.calculator.net/carbohydrate-calculator.html";

    // all the element locators - grabbed these ids from inspecting the page
    private static final By AGE_INPUT = By.id("cage");
    private static final By GENDER_MALE = By.id("csex1");
    private static final By GENDER_FEMALE = By.id("csex2");
    private static final By HEIGHT_FEET = By.id("cheightfeet");
    private static final By HEIGHT_INCHES = By.id("cheightinch");
    private static final By HEIGHT_CM = By.id("cheightmeter");
    private static final By WEIGHT_LBS = By.id("cpound");
    private static final By WEIGHT_KG = By.id("ckg");
    private static final By ACTIVITY_LEVEL = By.id("cactivity");
    private static final By CALCULATE_BUTTON = By.xpath("//input[@value='Calculate']");
    private static final By UNIT_TYPE = By.id("ctype");
    private static final By US_HEIGHT_WEIGHT_TABLE = By.id("standardheightweight");
    private static final By METRIC_HEIGHT_WEIGHT_TABLE = By.id("metricheightweight");
    private static final By RESULT_BIG_TEXT = By.className("bigtext");
    private static final By RESULT_TABLE = By.className("cinfoT");
    private static final By RESULT_HEADING = By.cssSelector("h2.h2result");

    public CarbohydrateCalculatorPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // opens the calculator page and waits for it to load
    public void navigateTo() {
        driver.get(PAGE_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(AGE_INPUT));
        dismissConsentPopup();
    }

    // the site sometimes shows a cookie/consent popup that blocks clicks
    // this tries to find and close it using javascript
    // fallback sleep - no reliable element to wait on for consent popup
    private void dismissConsentPopup() {
        try {
            Thread.sleep(2000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                "var buttons = document.querySelectorAll('button, .fc-cta-consent, .fc-button, [aria-label=\"Consent\"]');" +
                "for (var i = 0; i < buttons.length; i++) {" +
                "  var text = buttons[i].textContent.toLowerCase();" +
                "  if (text.includes('consent') || text.includes('agree') || text.includes('accept') || text.includes('ok')) {" +
                "    buttons[i].click(); return;" +
                "  }" +
                "}"
            );
            Thread.sleep(500);
        } catch (Exception ignored) {}
    }

    // switches between US Units and Metric Units tabs
    // had to use javascript here because the tabs use a js function called popMenu()
    public void selectUnitSystem(String unitSystem) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        if (unitSystem.equalsIgnoreCase("US Units") || unitSystem.equalsIgnoreCase("standard")) {
            js.executeScript("popMenu('standard')");
            wait.until(ExpectedConditions.visibilityOfElementLocated(HEIGHT_FEET));
        } else if (unitSystem.equalsIgnoreCase("Metric Units") || unitSystem.equalsIgnoreCase("metric")) {
            js.executeScript("popMenu('metric')");
            wait.until(ExpectedConditions.visibilityOfElementLocated(HEIGHT_CM));
        }
    }

    public void enterAge(String age) {
        WebElement ageField = wait.until(ExpectedConditions.visibilityOfElementLocated(AGE_INPUT));
        ageField.clear();
        ageField.sendKeys(age);
    }

    // using javascript click for gender because the radio buttons are hidden
    // behind custom styling so normal selenium click doesnt work
    public void selectGender(String gender) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        if (gender.equalsIgnoreCase("Male")) {
            wait.until(ExpectedConditions.presenceOfElementLocated(GENDER_MALE));
            js.executeScript("document.getElementById('csex1').click()");
        } else {
            wait.until(ExpectedConditions.presenceOfElementLocated(GENDER_FEMALE));
            js.executeScript("document.getElementById('csex2').click()");
        }
    }

    // US units height needs both feet and inches
    public void enterHeightFeetInches(String feet, String inches) {
        WebElement feetField = wait.until(ExpectedConditions.visibilityOfElementLocated(HEIGHT_FEET));
        feetField.clear();
        feetField.sendKeys(feet);

        WebElement inchesField = driver.findElement(HEIGHT_INCHES);
        inchesField.clear();
        inchesField.sendKeys(inches);
    }

    public void enterHeightCm(String cm) {
        WebElement cmField = wait.until(ExpectedConditions.visibilityOfElementLocated(HEIGHT_CM));
        cmField.clear();
        cmField.sendKeys(cm);
    }

    public void enterWeightLbs(String lbs) {
        WebElement lbsField = wait.until(ExpectedConditions.visibilityOfElementLocated(WEIGHT_LBS));
        lbsField.clear();
        lbsField.sendKeys(lbs);
    }

    public void enterWeightKg(String kg) {
        WebElement kgField = wait.until(ExpectedConditions.visibilityOfElementLocated(WEIGHT_KG));
        kgField.clear();
        kgField.sendKeys(kg);
    }

    // loops through dropdown options to find one that contains the level text
    // did it this way because the option text has extra stuff like "(exercise 1-3 days/week)"
    public void selectActivityLevel(String level) {
        WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(ACTIVITY_LEVEL));
        Select select = new Select(dropdown);

        List<WebElement> options = select.getOptions();
        for (WebElement option : options) {
            String text = option.getText().toLowerCase();
            if (text.contains(level.toLowerCase())) {
                select.selectByVisibleText(option.getText());
                return;
            }
        }
        select.selectByVisibleText(level);
    }

    // also using js click here because the consent popup sometimes covers the button
    public void clickCalculate() {
        wait.until(ExpectedConditions.presenceOfElementLocated(CALCULATE_BUTTON));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("document.querySelector(\"input[value='Calculate']\").click()");
    }

    // checks if the result table showed up after clicking calculate
    public boolean isResultDisplayed() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(RESULT_HEADING));
            return driver.findElement(RESULT_TABLE).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // checks if an error/validation message appeared instead of results
    // uses a shorter timeout so error test cases don't wait the full 15 seconds
    public boolean isErrorDisplayed() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            shortWait.until(ExpectedConditions.presenceOfElementLocated(RESULT_HEADING));
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    // grabs the calorie number from the "Weight Maintenance" row in the results table
    // the table has class "cinfoT", second row is the maintenance row, second column has calories
    // text looks like "2,336 Calories" so we strip out everything except digits
    public int getMaintenanceCalories() {
        wait.until(ExpectedConditions.presenceOfElementLocated(RESULT_TABLE));
        WebElement calorieCell = driver.findElement(
                By.xpath("//table[@class='cinfoT']//tr[2]/td[2]"));
        String text = calorieCell.getText().trim();
        String numericPart = text.replaceAll("[^0-9]", "");
        if (numericPart.isEmpty()) {
            return -1;
        }
        return Integer.parseInt(numericPart);
    }

    // for TC-14: fills out the form and calculates for each activity level
    // returns a map with activity level -> calorie value so we can compare them
    // has to reload the page each time because the form doesnt persist after calculating
    public Map<String, Integer> calculateForAllActivityLevels(String age, String gender,
            String heightCm, String weightKg) {
        String[] levels = {"Sedentary", "Light", "Moderate", "Active", "Very Active", "Extra Active"};
        Map<String, Integer> results = new LinkedHashMap<>();

        for (String level : levels) {
            navigateTo();
            selectUnitSystem("Metric Units");
            enterAge(age);
            selectGender(gender);
            enterHeightCm(heightCm);
            enterWeightKg(weightKg);
            selectActivityLevel(level);
            clickCalculate();
            int calories = getMaintenanceCalories();
            results.put(level, calories);
        }

        return results;
    }

    // these methods check which unit fields are visible on the page
    // used for TC-17 to verify switching between US and Metric units works

    public boolean isUSHeightWeightDisplayed() {
        try {
            WebElement usTable = driver.findElement(US_HEIGHT_WEIGHT_TABLE);
            return usTable.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isMetricHeightWeightDisplayed() {
        try {
            WebElement metricTable = driver.findElement(METRIC_HEIGHT_WEIGHT_TABLE);
            return metricTable.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isHeightFeetDisplayed() {
        try {
            return driver.findElement(HEIGHT_FEET).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isHeightCmDisplayed() {
        try {
            return driver.findElement(HEIGHT_CM).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isWeightLbsDisplayed() {
        try {
            return driver.findElement(WEIGHT_LBS).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isWeightKgDisplayed() {
        try {
            return driver.findElement(WEIGHT_KG).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
