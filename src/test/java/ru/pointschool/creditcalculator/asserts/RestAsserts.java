package ru.pointschool.creditcalculator.asserts;

import io.restassured.response.Response;
import ru.pointschool.creditcalculator.models.CalculationResult;
import ru.pointschool.creditcalculator.models.CalculationResultResponseBody;
import org.assertj.core.api.Assertions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_INTERNAL_ERROR;

/**
 * Класс для проверки ответов REST API
 * Предоставляет fluent API для ассертов над HTTP-ответами
 */
@SuppressWarnings("unused")
public class RestAsserts {

    Response response;
    
    public RestAsserts(Response response){
        this.response = response;
    }

    public static RestAsserts assertThat(Response response){
        return new RestAsserts(response);
    }

    /**
     * Проверяет, что статус код ответа равен ожидаемому
     *
     * @param expectedCode ожидаемый статус код
     * @return текущий экземпляр RestAsserts для цепочки вызовов
     */
    public RestAsserts isCorrectCode(int expectedCode){
        assertEquals(expectedCode, this.response.getStatusCode(), "");
        return this;
    }


    /**
     * Проверяет, что статус код равен ожидаемому
     */
    public RestAsserts hasStatusCode(int expectedStatusCode) {
        Assertions.assertThat(this.response.statusCode())
                .as("Статус код должен быть " + expectedStatusCode)
                .isEqualTo(expectedStatusCode);
        return this;
    }

    /**
     * Проверяет, что статус код находится в диапазоне 4xx
     */
    public RestAsserts hasErrorStatusCode() {
        Assertions.assertThat(this.response.statusCode())
                .as("Ожидается код ошибки 4xx")
                .isGreaterThanOrEqualTo(HTTP_BAD_REQUEST)
                .isLessThan(HTTP_INTERNAL_ERROR);
        return this;
    }

    /**
     * Проверяет, что Content-Type начинается с указанного значения
     */
    public RestAsserts hasContentType(String expectedContentType) {
        Assertions.assertThat(this.response.contentType())
                .as("Content-Type должен быть " + expectedContentType)
                .startsWith(expectedContentType);
        return this;
    }

    /**
     * Проверяет, что Content-Type является application/json
     */
    public RestAsserts hasJsonContentType() {
        return hasContentType("application/json");
    }

    /**
     * Проверяет наличие поля в JSON ответе
     */
    public RestAsserts hasField(String fieldName) {
        Assertions.assertThat(this.response.jsonPath().get(fieldName) != null)
                .as("Поле " + fieldName + " должно присутствовать")
                .isTrue();
        return this;
    }

    /**
     * Проверяет, что поле является строкой и не пустое
     */
    public RestAsserts hasNonEmptyStringField(String fieldName) {
        Assertions.assertThat(this.response.jsonPath().getString(fieldName))
                .as(fieldName + " должен быть строкой")
                .isInstanceOf(String.class)
                .isNotNull()
                .isNotEmpty();
        return this;
    }

    /**
     * Проверяет структуру JSON ответа (наличие полей min и max)
     */
    public RestAsserts hasValidJsonStructure() {
        return hasField("min")
                .hasField("max")
                .hasNonEmptyStringField("min")
                .hasNonEmptyStringField("max");
    }

    /**
     * Проверяет, что ответ содержит валидный CalculationResult
     */
    public RestAsserts hasValidCalculationResult() {
        if (this.response.statusCode() == HTTP_OK) {
            CalculationResult result = this.response.as(CalculationResultResponseBody.class).mapTo();
            Assertions.assertThat(result.getMonthlyPayment())
                    .as("Ежемесячный платеж должен быть не пустым")
                    .isNotNull()
                    .isNotEmpty();
            Assertions.assertThat(result.getNote())
                    .as("Примечание должно быть заполнено")
                    .isNotNull()
                    .isNotEmpty();
        } else {
            throw new AssertionError("Ожидался статус код " + HTTP_OK + ", но получен: " + this.response.statusCode());
        }
        return this;
    }

    /**
     * Проверяет, что ежемесячный платеж содержит символ рубля и разделитель диапазона
     */
    public RestAsserts hasValidPaymentFormat() {
        if (this.response.statusCode() == HTTP_OK) {
            CalculationResult result = this.response.as(CalculationResultResponseBody.class).mapTo();
            Assertions.assertThat(result.getMonthlyPayment())
                    .as("Ежемесячный платеж должен быть рассчитан")
                    .isNotNull()
                    .isNotEmpty()
                    .contains("₽")
                    .contains(" - ");
        }
        return this;
    }

    /**
     * Комбинированная проверка: статус код 200 + JSON Content-Type + валидный CalculationResult
     * Выносит повторяющийся код из тестов
     */
    public RestAsserts isSuccessfulResponse() {
        return hasStatusCode(HTTP_OK)
                .hasJsonContentType()
                .hasValidCalculationResult();
    }

    /**
     * Комбинированная проверка: статус код 200 + валидный CalculationResult (без проверки Content-Type)
     * Выносит повторяющийся код из тестов
     */
    public RestAsserts isSuccessfulResponseWithResult() {
        return hasStatusCode(HTTP_OK)
                .hasValidCalculationResult();
    }

    /**
     * Комбинированная проверка: статус код 200 + валидный формат платежа
     * Выносит повторяющийся код из тестов
     */
    public RestAsserts isSuccessfulResponseWithPaymentFormat() {
        return hasStatusCode(HTTP_OK)
                .hasJsonContentType()
                .hasValidPaymentFormat();
    }


    /**
     * Получает CalculationResult из ответа (для случаев, когда нужен доступ к объекту)
     */
    public CalculationResult getCalculationResult() {
        if (this.response.statusCode() == HTTP_OK) {
            return this.response.as(CalculationResultResponseBody.class).mapTo();
        } else {
            throw new AssertionError("Нельзя получить CalculationResult при статусе: " + this.response.statusCode());
        }
    }
}
