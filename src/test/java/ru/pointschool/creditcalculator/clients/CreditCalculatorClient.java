package ru.pointschool.creditcalculator.clients;

import ru.pointschool.creditcalculator.models.CalculationResult;
import io.restassured.response.Response;
import org.hamcrest.Matchers;

import static io.restassured.RestAssured.given;

/**
 * API клиент для работы с эндпойнтом кредитного калькулятора
 */
public class CreditCalculatorClient {

    /**
     * Выполняет расчет кредита и возвращает Response
     *
     * @param desiredLoan желаемая сумма кредита (100,000 - 500,000 ₽)
     * @param initialPayment первоначальный взнос (0 - 50% от суммы кредита)
     * @param creditTerm срок кредита (12 - 60 месяцев)
     * @return Response объект с результатом запроса
     */
    public static Response calculateCredit(int desiredLoan, int initialPayment, int creditTerm) {
        return calculateRaw(desiredLoan, initialPayment, creditTerm);
    }

    /**
     * Выполняет расчет кредита с логированием URI
     *
     * @param desiredLoan желаемая сумма кредита
     * @param initialPayment первоначальный взнос
     * @param creditTerm срок кредита
     * @return Response объект с результатом запроса
     */
    public static Response calculateRaw(int desiredLoan, int initialPayment, int creditTerm) {
        return given()
                .param("desiredLoan", desiredLoan)
                .param("initialPayment", initialPayment)
                .param("creditTerm", creditTerm)
                .log().uri()
                .when()
                .get("/calculator/short-result")
                .then()
                .log().ifStatusCodeMatches(Matchers.not(Matchers.equalTo(200)))
                .extract().response();
    }

    /**
     * Выполняет расчет кредита и возвращает десериализованный объект
     *
     * @param desiredLoan желаемая сумма кредита
     * @param initialPayment первоначальный взнос
     * @param creditTerm срок кредита
     * @return CalculationResult объект с результатами расчета
     */
    public static CalculationResult calculate(int desiredLoan, int initialPayment, int creditTerm) {
        return given()
                .param("desiredLoan", desiredLoan)
                .param("initialPayment", initialPayment)
                .param("creditTerm", creditTerm)
                .when()
                .get("/calculator/short-result")
                .then()
                .statusCode(200)
                .extract().as(CalculationResult.class);
    }

    /**
     * Выполняет расчет кредита с произвольными параметрами
     * Используется для негативных тестов с отсутствующими или невалидными параметрами
     *
     * @param keyValuePairs пары ключ-значение для параметров запроса (должно быть четное количество)
     * @return Response объект с результатом запроса
     * @throws IllegalArgumentException если количество параметров нечетное
     */
    public static Response calculateWithParams(Object... keyValuePairs) {
        if (keyValuePairs.length % 2 != 0) {
            throw new IllegalArgumentException(
                    "Количество параметров должно быть четным (пары ключ-значение). Получено: " + keyValuePairs.length
            );
        }
        var request = given();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            request.param(keyValuePairs[i].toString(), keyValuePairs[i + 1]);
        }
        return request
                .log().uri()
                .when()
                .get("/calculator/short-result")
                .then()
                .log().ifStatusCodeMatches(Matchers.not(Matchers.equalTo(200)))
                .extract().response();
    }
}

