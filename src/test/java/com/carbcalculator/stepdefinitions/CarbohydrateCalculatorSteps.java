package com.carbcalculator.stepdefinitions;

import com.carbcalculator.hooks.Hooks;
import com.carbcalculator.pages.CarbohydrateCalculatorPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertTrue;

// step definitions that map to the gherkin steps in the feature file
// each method here corresponds to a Given/When/Then step
public class CarbohydrateCalculatorSteps {

    private WebDriver driver;
    private CarbohydrateCalculatorPage calculatorPage;
    private Map<String, Integer> activityLevelResults; // stores results for TC-14

    // gets the driver from hooks and creates the page object
    // only runs once per scenario since we check if driver is null
    private void initDriver() {
        if (driver == null) {
            driver = Hooks.getDriver();
            calculatorPage = new CarbohydrateCalculatorPage(driver);
        }
    }

    // --- navigation ---

    @Given("the user navigates to the Carbohydrate Calculator page")
    public void theUserNavigatesToTheCarbohydrateCalculatorPage() {
        initDriver();
        calculatorPage.navigateTo();
    }

    // --- form input steps ---

    @When("the user selects {string}")
    public void theUserSelectsUnitSystem(String unitSystem) {
        initDriver();
        calculatorPage.selectUnitSystem(unitSystem);
    }

    @When("the user enters age {string}")
    public void theUserEntersAge(String age) {
        initDriver();
        calculatorPage.enterAge(age);
    }

    @When("the user selects gender {string}")
    public void theUserSelectsGender(String gender) {
        initDriver();
        calculatorPage.selectGender(gender);
    }

    @When("the user enters height feet {string} and inches {string}")
    public void theUserEntersHeightFeetAndInches(String feet, String inches) {
        initDriver();
        calculatorPage.enterHeightFeetInches(feet, inches);
    }

    @When("the user enters height in cm {string}")
    public void theUserEntersHeightInCm(String cm) {
        initDriver();
        calculatorPage.enterHeightCm(cm);
    }

    @When("the user enters weight in pounds {string}")
    public void theUserEntersWeightInPounds(String pounds) {
        initDriver();
        calculatorPage.enterWeightLbs(pounds);
    }

    @When("the user enters weight in kg {string}")
    public void theUserEntersWeightInKg(String kg) {
        initDriver();
        calculatorPage.enterWeightKg(kg);
    }

    @When("the user selects activity level {string}")
    public void theUserSelectsActivityLevel(String level) {
        initDriver();
        calculatorPage.selectActivityLevel(level);
    }

    @When("the user clicks Calculate")
    public void theUserClicksCalculate() {
        initDriver();
        calculatorPage.clickCalculate();
    }

    // --- result verification steps ---

    @Then("the results section should be displayed")
    public void theResultsSectionShouldBeDisplayed() {
        initDriver();
        assertTrue("Results section should be visible after calculation",
                calculatorPage.isResultDisplayed());
    }

    @Then("the results should show a calorie value greater than {int}")
    public void theResultsShouldShowACalorieValueGreaterThan(int minCalories) {
        initDriver();
        int actualCalories = calculatorPage.getMaintenanceCalories();
        assertTrue("Calorie value (" + actualCalories + ") should be greater than " + minCalories,
                actualCalories > minCalories);
    }

    // --- outcome verification for Scenario Outline (TC-04 through TC-07) ---

    @Then("the result should be {string}")
    public void theResultShouldBe(String outcome) {
        initDriver();
        if (outcome.equalsIgnoreCase("success")) {
            assertTrue("Expected results to be displayed for valid input",
                    calculatorPage.isResultDisplayed());
        } else {
            assertTrue("Expected an error for invalid input",
                    calculatorPage.isErrorDisplayed());
        }
    }

    // --- unit switching verification steps (TC-17) ---

    @Then("the height fields should show feet and inches")
    public void theHeightFieldsShouldShowFeetAndInches() {
        initDriver();
        assertTrue("Height feet field should be displayed for US Units",
                calculatorPage.isHeightFeetDisplayed());
    }

    @Then("the weight field should show pounds")
    public void theWeightFieldShouldShowPounds() {
        initDriver();
        assertTrue("Weight pounds field should be displayed for US Units",
                calculatorPage.isWeightLbsDisplayed());
    }

    @Then("the height field should show centimeters")
    public void theHeightFieldShouldShowCentimeters() {
        initDriver();
        assertTrue("Height cm field should be displayed for Metric Units",
                calculatorPage.isHeightCmDisplayed());
    }

    @Then("the weight field should show kilograms")
    public void theWeightFieldShouldShowKilograms() {
        initDriver();
        assertTrue("Weight kg field should be displayed for Metric Units",
                calculatorPage.isWeightKgDisplayed());
    }

    // --- activity level monotonicity steps (TC-14) ---

    // runs the calculation for all 6 activity levels and stores results
    @When("the user calculates for all activity levels")
    public void theUserCalculatesForAllActivityLevels() {
        initDriver();
        activityLevelResults = calculatorPage.calculateForAllActivityLevels("30", "Male", "175", "75");
    }

    // compares each activity level to the one before it
    // they should be strictly increasing (sedentary < light < moderate etc)
    @Then("each activity level should produce strictly higher calories than the previous")
    public void eachActivityLevelShouldProduceStrictlyHigherCalories() {
        initDriver();
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(activityLevelResults.entrySet());

        for (int i = 1; i < entries.size(); i++) {
            String prevLevel = entries.get(i - 1).getKey();
            int prevCal = entries.get(i - 1).getValue();
            String currLevel = entries.get(i).getKey();
            int currCal = entries.get(i).getValue();

            assertTrue(
                    "Expected " + currLevel + " (" + currCal + ") > " + prevLevel + " (" + prevCal + ")",
                    currCal > prevCal
            );
        }
    }
}
