package org.sapar;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.sapar.client.OrderClient;
import org.sapar.data.OrderFactory;
import org.sapar.model.OrderCreateRequest;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

class CreateOrderTest {

    private OrderClient orderClient;
    private Integer createdTrack;

    @BeforeEach
    @Step("Initialize OrderClient")
    void setUp() {
        orderClient = new OrderClient();
        createdTrack = null;
    }

    @AfterEach
    @Step("Cancel created order if track exists")
    void tearDown() {
        if (createdTrack != null) {
            orderClient.cancelOrder(createdTrack);
        }
    }

    static Stream<Arguments> colorCases() {
        return Stream.of(
                Arguments.of("Single color BLACK", List.of("BLACK")),
                Arguments.of("Single color GREY", List.of("GREY")),
                Arguments.of("Both colors BLACK and GREY", List.of("BLACK", "GREY")),
                Arguments.of("No color (empty list)", List.of())
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("colorCases")
    @DisplayName("Should create order with different color options and return track")
    void shouldCreateOrderWithColors(String caseName, List<String> colors) {
        OrderCreateRequest request = OrderFactory.orderWithColors(colors);
        ValidatableResponse response = orderClient.createOrder(request);
        createdTrack = verifyOrderCreatedAndExtractTrack(response);
    }

    @Step("Verify 201 status code and non-null track in response")
    private Integer verifyOrderCreatedAndExtractTrack(ValidatableResponse response) {
        return response.statusCode(201)
                .body("track", notNullValue())
                .extract()
                .path("track");
    }
}