package org.sapar;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sapar.client.CourierClient;
import org.sapar.data.CourierFactory;
import org.sapar.model.CourierCreateRequest;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CreateCourierTest {
    private CourierClient courierClient;
    private CourierCreateRequest createdCourier;

    @BeforeEach
    @Step("Initialize courier client")
    void setUp() {
        courierClient = new CourierClient();
        createdCourier = null;
    }

    @AfterEach
    @Step("Clean up created courier if it exists")
    void tearDown() {
        if (createdCourier != null && createdCourier.getLogin() != null && createdCourier.getPassword() != null) {
            Integer id = courierClient
                    .loginCourier(CourierFactory.loginFrom(createdCourier))
                    .extract()
                    .path("id");
            if (id != null) {
                courierClient.deleteCourier(id);
            }
        }
    }

    @Test
    @DisplayName("Courier can be created with valid data and returns 201 + ok: true")
    void shouldCreateCourierWithValidData() {
        ValidatableResponse response = courierClient.createCourier(CourierFactory.validCourier());
        verifyCreatedOk(response);
    }

    @Test
    @DisplayName("Cannot create two couriers with identical login data")
    void shouldNotCreateDuplicateCourier() {
        createdCourier = CourierFactory.validCourier();
        ValidatableResponse response = courierClient.createCourier(createdCourier);
        verifyCreatedOk(response);

        ValidatableResponse duplicateResponse = courierClient.createCourier(createdCourier);
        verifyConflictError(duplicateResponse);
    }

    @Test
    @DisplayName("Cannot create courier without login")
    void shouldFailWhenLoginIsMissing() {
        CourierCreateRequest requestWithoutLogin = CourierFactory.courierWithoutLogin();

        ValidatableResponse response = courierClient.createCourier(requestWithoutLogin);
        verifyBadRequestError(response);
    }

    @Test
    @DisplayName("Cannot create courier without password")
    void shouldFailWhenPasswordIsMissing() {
        CourierCreateRequest requestWithoutPassword = CourierFactory.courierWithoutPassword();

        ValidatableResponse response = courierClient.createCourier(requestWithoutPassword);
        verifyBadRequestError(response);
    }

    @Step("Verify 201 status code and ok=true in response body")
    private void verifyCreatedOk(ValidatableResponse response) {
        response.statusCode(201)
                .body("ok", equalTo(true));
    }

    @Step("Verify error status and non-empty message on duplicate courier")
    private void verifyConflictError(ValidatableResponse response) {
        response.statusCode(409)
                .body("message", notNullValue());
    }

    @Step("Verify 400 status code and non-empty message on missing required field")
    private void verifyBadRequestError(ValidatableResponse response) {
        response.statusCode(400)
                .body("message", notNullValue());
    }
}
