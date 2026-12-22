package org.sapar;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.sapar.client.OrderClient;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class GetOrdersListTest {

    private OrderClient orderClient;

    @BeforeEach
    @Step("Initialize OrderClient")
    void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Should return non-empty list of orders")
    void shouldReturnOrdersList() {
        ValidatableResponse response = orderClient.getOrdersList();
        verifyOrdersListResponse(response);
    }

    @Step("Verify 200 status code and non-empty orders list")
    private void verifyOrdersListResponse(ValidatableResponse response) {
        response.statusCode(200)
                .body("orders", notNullValue())
                .body("orders", not(empty()));
    }
}