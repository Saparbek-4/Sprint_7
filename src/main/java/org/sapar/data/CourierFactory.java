package org.sapar.data;

import io.qameta.allure.Step;
import org.sapar.model.CourierCreateRequest;
import org.sapar.model.CourierLoginRequest;

import java.util.UUID;

public class CourierFactory {
    @Step("Generate unique courier payload")
    public static CourierCreateRequest validCourier() {
        String suf = UUID.randomUUID().toString().substring(0, 8);
        return new CourierCreateRequest(
                "courier=" + suf,
                "pass=" + suf,
                "name=" + suf
        );
    }

    public static CourierLoginRequest loginFrom(CourierCreateRequest createdCourier) {
        return new CourierLoginRequest(createdCourier.getLogin(), createdCourier.getPassword());
    }

    public static CourierCreateRequest courierWithoutLogin() {
        String suf = UUID.randomUUID().toString().substring(0, 8);
        return new CourierCreateRequest("", String.format("pass=%s", suf), String.format("name=%s", suf));
    }

    public static CourierCreateRequest courierWithoutPassword() {
        String suf = UUID.randomUUID().toString().substring(0, 8);
        return new CourierCreateRequest(String.format("courier=%s", suf), "", String.format("name=%s", suf));

    }
}
