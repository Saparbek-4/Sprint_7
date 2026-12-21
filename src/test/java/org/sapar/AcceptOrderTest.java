package org.sapar;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sapar.client.CourierClient;
import org.sapar.client.OrderClient;
import org.sapar.data.CourierFactory;
import org.sapar.data.OrderFactory;
import org.sapar.model.CourierCreateRequest;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class AcceptOrderTest {

    private CourierClient courierClient;
    private OrderClient orderClient;
    private Integer courierId;
    private Integer orderTrack;
    private Integer orderId;

    @BeforeEach
    @Step("Prepare test courier and order")
    void setUp() {
        courierClient = new CourierClient();
        orderClient = new OrderClient();

        CourierCreateRequest courierRequest = CourierFactory.validCourier();
        courierClient.createCourier(courierRequest).statusCode(201);
        courierId = courierClient
                .loginCourier(CourierFactory.loginFrom(courierRequest))
                .statusCode(200)
                .extract()
                .path("id");

        orderTrack = orderClient.createOrder(OrderFactory.orderWithColors(List.of("BLACK")))
                .statusCode(201)
                .extract()
                .path("track");

        orderId = orderClient.getOrderByTrack(orderTrack)
                .statusCode(200)
                .extract()
                .path("order.id");
    }

    @AfterEach
    @Step("Clean up test order and courier")
    void tearDown() {
        if (orderTrack != null) {
            orderClient.cancelOrder(orderTrack);
        }
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Should accept order and return ok: true")
    void shouldAcceptOrderSuccessfully() {
        ValidatableResponse response = orderClient.acceptOrder(orderId, courierId);
        verifyAcceptSuccess(response);
    }

    @Test
    @DisplayName("Should fail when courierId is missing")
    void shouldFailWhenCourierIdIsMissing() {
        ValidatableResponse response = orderClient.acceptOrder(orderId, null);
        verifyAcceptError(response, 400);
    }

    @Test
    @DisplayName("Should fail when courierId is invalid/non-existent")
    void shouldFailWhenCourierIdIsInvalid() {
        ValidatableResponse response = orderClient.acceptOrder(orderId, 999_999_999);
        verifyAcceptError(response, 404);
    }

    @Test
    @DisplayName("Should fail when order id is missing")
    void shouldFailWhenOrderIdIsMissing() {
        ValidatableResponse response = orderClient.acceptOrder(null, courierId);
        verifyAcceptError(response, 404);
    }

    @Test
    @DisplayName("Should fail when order id is invalid/non-existent")
    void shouldFailWhenOrderIdIsInvalid() {
        ValidatableResponse response = orderClient.acceptOrder(999_999_999, courierId);
        verifyAcceptError(response, 404);
    }

    @Step("Verify 200 status code and ok: true on order acceptance")
    private void verifyAcceptSuccess(ValidatableResponse response) {
        response.statusCode(200)
                .body("ok", equalTo(true));
    }

    @Step("Verify error status code {expectedStatus} and non-null message")
    private void verifyAcceptError(ValidatableResponse response, int expectedStatus) {
        response.statusCode(expectedStatus)
                .body("message", notNullValue());
    }
}