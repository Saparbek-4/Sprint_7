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
import org.sapar.model.CourierLoginRequest;
import static org.hamcrest.Matchers.notNullValue;

public class LoginCourierTest {
    private CourierClient courierClient;
    private CourierCreateRequest createdCourier;
    private Integer courierId;

    @BeforeEach
    @Step("Initialize client and create courier")
    void setUp() {
        courierClient = new CourierClient();
        createdCourier = CourierFactory.validCourier();
        courierClient.createCourier(createdCourier);
    }

    @AfterEach
    @Step("Clean up created courier if it exists")
    void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Courier can log in with valid data and receives valid id")
    void shouldLoginWithValidDataAndReturnsId() {
        CourierLoginRequest courierLoginRequest = CourierFactory.loginFrom(createdCourier);

        ValidatableResponse response = courierClient.loginCourier(courierLoginRequest);
        courierId = verifyLoginSuccessAndExtractId(response);
    }

    @Test
    @DisplayName("Courier should fail when login is wrong")
    void shouldFailWhenLoginIsWrong() {
        CourierLoginRequest wrongLoginRequest = new CourierLoginRequest(
                "wrong_" + createdCourier.getLogin(),
                createdCourier.getPassword()
        );

        ValidatableResponse response = courierClient.loginCourier(wrongLoginRequest);
        verifyNotFoundError(response);
    }

    @Test
    @DisplayName("Courier should fail when password is wrong")
    void shouldFailWhenPasswordIsWrong() {
        CourierLoginRequest wrongLoginRequest = new CourierLoginRequest(
                createdCourier.getLogin(),
                "wrong_" + createdCourier.getPassword()
        );

        ValidatableResponse response = courierClient.loginCourier(wrongLoginRequest);
        verifyNotFoundError(response);
    }

    @Test
    @DisplayName("Courier should fail when login is missed")
    void shouldFailWhenLoginIsMissing() {
        CourierLoginRequest missingLoginRequest = new CourierLoginRequest(
                null,
                createdCourier.getPassword()
        );

        ValidatableResponse response = courierClient.loginCourier(missingLoginRequest);
        verifyMissingCredentialsError(response);
    }

    @Test
    @DisplayName("Courier should fail when password is missed")
    void shouldFailWhenPasswordIsMissing() {
        CourierLoginRequest missingPasswordRequest = new CourierLoginRequest(
                createdCourier.getLogin(),
                null
        );

        ValidatableResponse response = courierClient.loginCourier(missingPasswordRequest);
        verifyMissingCredentialsError(response);
    }

    @Test
    @DisplayName("Courier should fail when logs in with not existing courier")
    void shouldFailWhenCourierDoesNotExist() {
        CourierCreateRequest newCourierRequest = CourierFactory.validCourier();
        CourierLoginRequest noneExistingCourierLoginRequest = new CourierLoginRequest(
                newCourierRequest.getLogin(),
                newCourierRequest.getPassword()
        );

        ValidatableResponse response = courierClient.loginCourier(noneExistingCourierLoginRequest);
        verifyNotFoundError(response);
    }

    @Step("Verify 200 status code and non-null id in login response")
    private Integer verifyLoginSuccessAndExtractId(ValidatableResponse response) {
        return response.statusCode(200)
                .body("id", notNullValue())
                .extract()
                .path("id");
    }

    @Step("Verify 400 status code and non-empty message on missing credentials")
    private void verifyMissingCredentialsError(ValidatableResponse response) {
        response.statusCode(400)
                .body("message", notNullValue());
    }

    @Step("Verify 404 status code and non-empty message when courier is not found")
    private void verifyNotFoundError(ValidatableResponse response) {
        response.statusCode(404)
                .body("message", notNullValue());
    }
}
