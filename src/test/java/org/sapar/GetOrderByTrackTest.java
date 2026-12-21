package org.sapar;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sapar.client.OrderClient;
import org.sapar.data.OrderFactory;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class GetOrderByTrackTest {

    private OrderClient orderClient;
    private Integer createdTrack;

    @BeforeEach
    @Step("Create order to obtain valid track number")
    void setUp() {
        orderClient = new OrderClient();
        createdTrack = orderClient.createOrder(OrderFactory.orderWithColors(List.of("GREY")))
                .statusCode(201)
                .extract()
                .path("track");
    }

    @AfterEach
    @Step("Cancel created order if track exists")
    void tearDown() {
        if (createdTrack != null) {
            orderClient.cancelOrder(createdTrack);
        }
    }

    @Test
    @DisplayName("Should return order object for valid track number")
    void shouldGetOrderByValidTrack() {
        ValidatableResponse response = orderClient.getOrderByTrack(createdTrack);
        response.statusCode(200)
                .body("order", notNullValue())
                .body("order.track", equalTo(createdTrack));
    }

    @Test
    @DisplayName("Should return error when track parameter is missing")
    void shouldFailWhenTrackIsMissing() {
        ValidatableResponse response = orderClient.getOrderByTrack(null);
        response.statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("Should return error when track number does not exist")
    void shouldFailWhenTrackDoesNotExist() {
        ValidatableResponse response = orderClient.getOrderByTrack(999_999_999);
        response.body("message", notNullValue());
    }
}