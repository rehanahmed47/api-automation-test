package stepdefinitions;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;

public class Hooks {

    @Before
    public void setUp(Scenario scenario) {
        System.out.println("Running: " + scenario.getName());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
