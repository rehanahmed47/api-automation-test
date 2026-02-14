package stepdefinitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.junit.Assert.*;

public class ApiStepDefinitions {

    private Response response;
    private String accessToken;
    private int agencyId;
    
    private String createdName;
    private String createdAddress;
    private String createdPhone;
    private String createdEmail;

    @Given("the base URL is {string}")
    public void theBaseUrlIs(String url) {
        RestAssured.baseURI = url;
    }

    @When("I send a POST request to {string} with payload:")
    public void iSendAPostRequestWithPayload(String endpoint, String payload) {
        response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    @When("I send an authenticated POST request to {string} with unique agency data:")
    public void iSendAnAuthenticatedPostRequestWithUniqueAgencyData(String endpoint, DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        
        String uniqueId = String.valueOf(System.currentTimeMillis());
        createdName = data.get("name");
        createdAddress = data.get("address");
        createdPhone = data.get("phone");
        createdEmail = "rehan_" + uniqueId + "@test.com";
        
        org.json.JSONObject payload = new org.json.JSONObject();
        payload.put("name", createdName);
        payload.put("address", createdAddress);
        payload.put("phone", createdPhone);
        payload.put("email", createdEmail);
        
        response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .body(payload.toString())
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    @When("I send an authenticated GET request to {string} using stored id")
    public void iSendAnAuthenticatedGetRequestUsingStoredId(String endpoint) {
        String fullEndpoint = endpoint.replace("{id}", String.valueOf(agencyId));
        
        response = given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get(fullEndpoint)
                .then()
                .extract()
                .response();
    }

    @Then("the response should contain message {string}")
    public void theResponseShouldContainMessage(String expectedMessage) {
        String actualMessage = response.jsonPath().getString("message");
        assertEquals(expectedMessage, actualMessage);
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        assertEquals(expectedStatusCode, response.getStatusCode());
    }

    @And("I extract and store the access token from response")
    public void iExtractAndStoreTheAccessTokenFromResponse() {
        accessToken = response.jsonPath().getString("tokens.access.token");
        assertNotNull(accessToken);
        assertFalse(accessToken.isEmpty());
    }

    @And("I extract and store the agency id from response")
    public void iExtractAndStoreTheAgencyIdFromResponse() {
        agencyId = response.jsonPath().getInt("agency.id");
        assertTrue(agencyId > 0);
    }

    @And("the agency response should match the created agency data")
    public void theAgencyResponseShouldMatchTheCreatedAgencyData() {
        // GetById returns data under "response" key
        String responseName = response.jsonPath().getString("response.name");
        String responseAddress = response.jsonPath().getString("response.address");
        String responsePhone = response.jsonPath().getString("response.phone");
        String responseEmail = response.jsonPath().getString("response.email");
        
        assertEquals(createdName, responseName);
        assertEquals(createdAddress, responseAddress);
        assertEquals(createdPhone, responsePhone);
        assertEquals(createdEmail, responseEmail);
    }
}
