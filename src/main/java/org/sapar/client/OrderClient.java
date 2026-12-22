package org.sapar.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.sapar.config.ApiConfig;
import org.sapar.model.OrderCreateRequest;

public class OrderClient extends BaseClient {

    @Step("Send POST /api/v1/orders to create order")
    public ValidatableResponse createOrder(OrderCreateRequest orderRequest) {
        return baseRequest()
                .body(orderRequest)
                .when()
                .post(ApiConfig.ORDERS_PATH)
                .then();
    }

    @Step("Cancel order by track {track}")
    public ValidatableResponse cancelOrder(Integer track) {
        return baseRequest()
                .queryParam("track", track)
                .when()
                .put(ApiConfig.ORDERS_PATH + "/cancel")
                .then();
    }

    @Step("Send GET /api/v1/orders to get orders list")
    public ValidatableResponse getOrdersList() {
        return baseRequest()
                .when()
                .get(ApiConfig.ORDERS_PATH)
                .then();
    }

    @Step("Send PUT /api/v1/orders/accept/{orderId} with courierId={courierId}")
    public ValidatableResponse acceptOrder(Integer orderId, Integer courierId) {
        var spec = baseRequest();
        if (courierId != null) {
            spec = spec.queryParam("courierId", courierId);
        }
        String targetPath = orderId == null
                ? ApiConfig.ORDERS_PATH + "/accept/"
                : ApiConfig.ORDERS_PATH + "/accept/" + orderId;

        return spec.when()
                .put(targetPath)
                .then();
    }

    @Step("Send GET /api/v1/orders/track with track number {track}")
    public ValidatableResponse getOrderByTrack(Integer track) {
        RequestSpecification req = baseRequest();
        if (track != null) {
            req = req.queryParam("t", track);
        }
        return req.when()
                .get(ApiConfig.ORDER_TRACK_PATH)
                .then();
    }
}