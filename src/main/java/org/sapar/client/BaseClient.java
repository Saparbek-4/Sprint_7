package org.sapar.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.sapar.config.ApiConfig;

import static io.restassured.RestAssured.given;

public class BaseClient {

    protected RequestSpecification baseRequest() {

        return given()
                .baseUri(ApiConfig.BASE_URL)
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured()); // attaching detailed data to the Allure report

    }

}
