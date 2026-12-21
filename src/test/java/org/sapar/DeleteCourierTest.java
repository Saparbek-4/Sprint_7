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

class DeleteCourierTest {

    private CourierClient courierClient;
    private Integer courierId;

    @BeforeEach
    @Step("Initialize courier")
    void setUp() {
        courierClient = new CourierClient();
        CourierCreateRequest courierRequest = CourierFactory.validCourier();

        courierClient.createCourier(courierRequest).statusCode(201);
        courierId = courierClient
                .loginCourier(CourierFactory.loginFrom(courierRequest))
                .statusCode(200)
                .extract()
                .path("id");
    }

    @AfterEach
    @Step("Clean up courier if still exists")
    void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Should delete existing courier and return ok: true")
    void shouldDeleteCourierSuccessfully() {
        ValidatableResponse response = courierClient.deleteCourier(courierId);
        verifyDeleteSuccess(response);
        courierId = null;
    }

    @Test
    @DisplayName("Should fail when courier id is missing")
    void shouldFailWhenIdIsMissing() {
        ValidatableResponse response = courierClient.deleteCourier(null);
        verifyNotFoundError(response, "when id is missing");
    }

    @Test
    @DisplayName("Should fail when courier id does not exist")
    void shouldFailWhenIdDoesNotExist() {
        int nonExistentId = 999_999_999;
        ValidatableResponse response = courierClient.deleteCourier(nonExistentId);
        verifyNotFoundError(response, "when courier is not found");
    }

    @Step("Verify 200 status code and ok: true")
    private void verifyDeleteSuccess(ValidatableResponse response) {
        response.statusCode(200)
                .body("ok", equalTo(true));
    }

    @Step("Verify 404 status code and non-empty message {reason}")
    private void verifyNotFoundError(ValidatableResponse response, String reason) {
        response.statusCode(404)
                .body("message", notNullValue());
    }
}