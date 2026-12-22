package org.sapar.data;

import org.sapar.model.OrderCreateRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class OrderFactory {

    public static OrderCreateRequest orderWithColors(List<String> colors) {
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        return new OrderCreateRequest(
                "Сапар_" + suffix,
                "Тестов_" + suffix,
                "Абая, " + suffix,
                "1",
                "+7 777 123 45 67",
                3,
                LocalDate.now().plusDays(1).toString(),
                "Автотест заказа " + suffix,
                colors
        );
    }
}