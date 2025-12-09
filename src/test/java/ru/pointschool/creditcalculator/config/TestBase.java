package ru.pointschool.creditcalculator.config;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import org.junit.jupiter.api.BeforeAll;

/**
 * Базовый класс для всех тестов
 * Настраивает RestAssured с базовым URL и таймаутами
 */
public class TestBase {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = ApiConfig.BASE_URL;
        RestAssured.useRelaxedHTTPSValidation();

        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", ApiConfig.CONNECTION_TIMEOUT_MS)
                        .setParam("http.socket.timeout", ApiConfig.SOCKET_TIMEOUT_MS));
    }
}

