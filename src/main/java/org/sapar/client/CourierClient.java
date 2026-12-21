package org.sapar.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.sapar.config.ApiConfig;
import org.sapar.model.CourierCreateRequest;
import org.sapar.model.CourierLoginRequest;

public class CourierClient extends BaseClient{

    @Step("Send POST /api/v1/courier/login to login courier")
    public ValidatableResponse loginCourier(CourierLoginRequest loginRequest) {
        return baseRequest()
                .body(loginRequest)
                .when()
                .post(ApiConfig.COURIER_LOGIN_PATH)
                .then();
    }

    @Step("Send POST /api/v1/courier to create courier")
    public ValidatableResponse createCourier(CourierCreateRequest createRequest) {
        return baseRequest()
                .body(createRequest)
                .when()
                .post(ApiConfig.COURIER_PATH)
                .then();
    }

    @Step("Send DELETE /api/v1/courier/{id} to delete courier")
    public ValidatableResponse deleteCourier(Integer id) {
        if (id == null) {
            return baseRequest()
                    .when()
                    .delete(ApiConfig.COURIER_PATH + "/")
                    .then();
        }

        return baseRequest()
                .pathParam("id", id)
                .when()
                .delete(ApiConfig.COURIER_PATH + "/{id}")
                .then();
    }
}
