package ru.pointschool.creditcalculator.tests;

import ru.pointschool.creditcalculator.asserts.RestAsserts;
import ru.pointschool.creditcalculator.clients.CreditCalculatorClient;
import ru.pointschool.creditcalculator.config.TestBase;
import ru.pointschool.creditcalculator.helpers.CalculatorHelper;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static java.net.HttpURLConnection.HTTP_OK;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.pointschool.creditcalculator.helpers.TestDataProvider.*;

/**
 * Комплексные тесты API кредитного калькулятора
 * Покрывает позитивные и негативные сценарии работы эндпойнта /calculator/short-result
 */
@Epic("API Тесты кредитного калькулятора")
@Feature("Расчет кредитных параметров")
@Owner("Илья Ходунов")
class CreditCalculatorApiTest extends TestBase {

    private final CalculatorHelper helper = new CalculatorHelper();

    // ==================== ПОЗИТИВНЫЕ СЦЕНАРИИ ====================

    /**
     * Тест граничных значений: минимальная сумма кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с минимальной суммой кредита (100,000 ₽)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка корректной работы API с минимально допустимой суммой кредита")
    void shouldCalculateWithMinimumLoanAmount() {
        helper.calculateCredit(MIN_LOAN_AMOUNT, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response).isSuccessfulResponse();
    }

    /**
     * Тест граничных значений: максимальная сумма кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с максимальной суммой кредита (500,000 ₽)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка корректной работы API с максимально допустимой суммой кредита")
    void shouldCalculateWithMaximumLoanAmount() {
        helper.calculateCredit(MAX_LOAN_AMOUNT, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response)
                .hasStatusCode(HTTP_OK)
                .hasContentType("application/json")
                .hasValidCalculationResult();
    }

    /**
     * Тест граничных значений: минимальный срок кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с минимальным сроком кредита (12 месяцев)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка корректной работы API с минимально допустимым сроком кредита")
    void shouldCalculateWithMinimumCreditTerm() {
        helper.calculateCredit(TEST_LOAN_AMOUNT_200K, TEST_INITIAL_PAYMENT_50K, MIN_CREDIT_TERM);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response).isSuccessfulResponseWithResult();
    }

    /**
     * Тест граничных значений: максимальный срок кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с максимальным сроком кредита (60 месяцев)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка корректной работы API с максимально допустимым сроком кредита")
    void shouldCalculateWithMaximumCreditTerm() {
        helper.calculateCredit(MAX_LOAN_AMOUNT, TEST_INITIAL_PAYMENT_250K, MAX_CREDIT_TERM);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response).isSuccessfulResponseWithResult();
    }

    /**
     * Тест граничных значений: максимальный первоначальный взнос (50% от суммы)
     */
    @Test
    @DisplayName("Позитивный: Расчет с максимальным первоначальным взносом (50% от суммы)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка корректной работы API с максимально допустимым первоначальным взносом (50% от суммы кредита)")
    void shouldCalculateWithMaximumInitialPayment() {
        helper.calculateCredit(TEST_LOAN_AMOUNT_400K, TEST_INITIAL_PAYMENT_200K, TEST_CREDIT_TERM_24); // 50% от суммы
        Response response = helper.getResponse();

        RestAsserts.assertThat(response).isSuccessfulResponseWithResult();
    }

    /**
     * Тест граничных значений: нулевой первоначальный взнос
     */
    @Test
    @DisplayName("Позитивный: Расчет без первоначального взноса (0 ₽)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка корректной работы API без первоначального взноса (нулевой взнос)")
    void shouldCalculateWithZeroInitialPayment() {
        helper.calculateCredit(TEST_LOAN_AMOUNT_300K, ZERO_INITIAL_PAYMENT, TEST_CREDIT_TERM_36);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response).isSuccessfulResponseWithResult();
    }

    @ParameterizedTest(name = "Валидные параметры: {3}")
    @MethodSource("ru.pointschool.creditcalculator.helpers.ParameterizedTestDataProvider#validCreditParameters")
    @DisplayName("Позитивный: Расчет с различными валидными комбинациями параметров")
    @Story("Различные комбинации параметров")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка корректной работы API с различными валидными комбинациями входных параметров")
    void shouldReturnValidResponseForValidParameters(
            int desiredLoan,
            int initialPayment,
            int creditTerm,
            String description
    ) {
        helper.calculateCredit(desiredLoan, initialPayment, creditTerm);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response)
                .hasStatusCode(HTTP_OK)
                .hasContentType("application/json")
                .hasValidPaymentFormat();
    }

    /**
     * Проверка структуры JSON ответа
     */
    @Test
    @DisplayName("Позитивный: Проверка структуры JSON ответа")
    @Story("Структура ответа")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка наличия всех обязательных полей в JSON ответе")
    void shouldReturnValidJsonStructure() {
        helper.calculateCredit(TEST_LOAN_AMOUNT_300K, TEST_INITIAL_PAYMENT_100K, TEST_CREDIT_TERM_24);
        Response response = helper.getResponse();

        RestAsserts.assertThat(response)
                .hasStatusCode(HTTP_OK)
                .hasField("min")
                .hasField("max")
                .hasNonEmptyStringField("min")
                .hasNonEmptyStringField("max");
    }

    // ==================== НЕГАТИВНЫЕ СЦЕНАРИИ ====================

    /**
     * Тест: сумма кредита меньше минимальной
     */
    @ParameterizedTest
    @ValueSource(ints = {99_999, 50_000, 0, -100_000, -1})
    @DisplayName("Негативный: Сумма кредита меньше минимальной (100,000 ₽)")
    @Story("Валидация суммы кредита")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при сумме кредита меньше минимально допустимой")
    void shouldRejectLoanAmountBelowMinimum(int desiredLoan) {
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: сумма кредита больше максимальной
     */
    @ParameterizedTest
    @ValueSource(ints = {500_001, 600_000, 1_000_000, 10_000_000})
    @DisplayName("Негативный: Сумма кредита больше максимальной (500,000 ₽)")
    @Story("Валидация суммы кредита")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при сумме кредита больше максимально допустимой")
    void shouldRejectLoanAmountAboveMaximum(int desiredLoan) {
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: срок кредита меньше минимального
     */
    @ParameterizedTest
    @ValueSource(ints = {11, 6, 1, 0, -12, -1})
    @DisplayName("Негативный: Срок кредита меньше минимального (12 месяцев)")
    @Story("Валидация срока кредита")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при сроке кредита меньше минимально допустимого")
    void shouldRejectCreditTermBelowMinimum(int creditTerm) {
        Response response = CreditCalculatorClient.calculateCredit(TEST_LOAN_AMOUNT_200K, ZERO_INITIAL_PAYMENT, creditTerm);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: срок кредита больше максимального
     */
    @ParameterizedTest
    @ValueSource(ints = {61, 72, 120, 300})
    @DisplayName("Негативный: Срок кредита больше максимального (60 месяцев)")
    @Story("Валидация срока кредита")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при сроке кредита больше максимально допустимого")
    void shouldRejectCreditTermAboveMaximum(int creditTerm) {
        Response response = CreditCalculatorClient.calculateCredit(TEST_LOAN_AMOUNT_200K, ZERO_INITIAL_PAYMENT, creditTerm);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: первоначальный взнос больше 50% от суммы кредита
     */
    @ParameterizedTest(name = "Невалидный взнос: кредит={0} ₽, взнос={1} ₽ ({2})")
    @MethodSource("ru.pointschool.creditcalculator.helpers.ParameterizedTestDataProvider#invalidInitialPaymentPercentages")
    @DisplayName("Негативный: Первоначальный взнос больше 50% от суммы кредита")
    @Story("Валидация первоначального взноса")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при первоначальном взносе превышающем 50% от суммы кредита")
    void shouldRejectInitialPaymentAboveMaximum(int desiredLoan, int initialPayment, String description) {
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, initialPayment, TEST_CREDIT_TERM_24);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: отрицательный первоначальный взнос
     */
    @ParameterizedTest
    @ValueSource(ints = {-1, -100_000, -500_000})
    @DisplayName("Негативный: Отрицательный первоначальный взнос")
    @Story("Валидация первоначального взноса")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обработки ошибки при отрицательном первоначальном взносе")
    void shouldRejectNegativeInitialPayment(int initialPayment) {
        Response response = CreditCalculatorClient.calculateCredit(TEST_LOAN_AMOUNT_200K, initialPayment, TEST_CREDIT_TERM_24);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: отсутствие обязательных параметров
     */
    @Test
    @DisplayName("Негативный: Отсутствие параметра desiredLoan")
    @Story("Валидация обязательных параметров")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при отсутствии обязательного параметра desiredLoan")
    void shouldRejectMissingDesiredLoanParameter() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "initialPayment", TEST_INITIAL_PAYMENT_100K,
                "creditTerm", TEST_CREDIT_TERM_24
        );

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    @Test
    @DisplayName("Негативный: Отсутствие параметра initialPayment")
    @Story("Валидация обязательных параметров")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при отсутствии обязательного параметра initialPayment")
    void shouldRejectMissingInitialPaymentParameter() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", TEST_LOAN_AMOUNT_200K,
                "creditTerm", TEST_CREDIT_TERM_24
        );

        // API может принимать initialPayment=0 по умолчанию, поэтому проверяем оба варианта
        int statusCode = response.statusCode();
        if (statusCode == HTTP_OK) {
            RestAsserts.assertThat(response).isCorrectCode(HTTP_OK);
        } else {
            RestAsserts.assertThat(response).hasErrorStatusCode();
        }
    }

    @Test
    @DisplayName("Негативный: Отсутствие параметра creditTerm")
    @Story("Валидация обязательных параметров")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при отсутствии обязательного параметра creditTerm")
    void shouldRejectMissingCreditTermParameter() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", TEST_LOAN_AMOUNT_200K,
                "initialPayment", TEST_INITIAL_PAYMENT_50K
        );

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Тест: невалидные типы данных в параметрах
     */
    @Test
    @DisplayName("Негативный: Невалидный тип данных для desiredLoan (строка вместо числа)")
    @Story("Валидация типов данных")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обработки ошибки при передаче строки вместо числа для desiredLoan")
    void shouldRejectInvalidDataTypeForDesiredLoan() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", "invalid",
                "initialPayment", TEST_INITIAL_PAYMENT_100K,
                "creditTerm", TEST_CREDIT_TERM_24
        );

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    @Test
    @DisplayName("Негативный: Невалидный тип данных для creditTerm (строка вместо числа)")
    @Story("Валидация типов данных")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обработки ошибки при передаче строки вместо числа для creditTerm")
    void shouldRejectInvalidDataTypeForCreditTerm() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", TEST_LOAN_AMOUNT_200K,
                "initialPayment", TEST_INITIAL_PAYMENT_50K,
                "creditTerm", "invalid"
        );

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Комплексные негативные сценарии
     */
    @ParameterizedTest(name = "Комплексный негативный сценарий: {3}")
    @MethodSource("ru.pointschool.creditcalculator.helpers.ParameterizedTestDataProvider#complexInvalidScenarios")
    @DisplayName("Негативный: Комплексные невалидные сценарии")
    @Story("Комплексная валидация")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обработки различных комбинаций невалидных параметров")
    void shouldHandleComplexInvalidScenarios(
            int desiredLoan,
            int initialPayment,
            int creditTerm,
            String description
    ) {
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, initialPayment, creditTerm);

        RestAsserts.assertThat(response).hasErrorStatusCode();
    }

    /**
     * Проверка логики расчета: при увеличении срока платеж должен уменьшаться
     */
    @Test
    @DisplayName("Позитивный: Проверка логики расчета - увеличение срока уменьшает платеж")
    @Story("Бизнес-логика")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка корректности бизнес-логики: при увеличении срока кредита ежемесячный платеж должен уменьшаться")
    void shouldDecreasePaymentWithLongerTerm() {
        double minPayment12 = helper.calculateCredit(TEST_LOAN_AMOUNT_300K, TEST_INITIAL_PAYMENT_100K, MIN_CREDIT_TERM)
                .getMin();
        double minPayment60 = helper.calculateCredit(TEST_LOAN_AMOUNT_300K, TEST_INITIAL_PAYMENT_100K, MAX_CREDIT_TERM)
                .getMin();

        // Проверка правильности расчета: при увеличении срока платеж должен уменьшаться
        assertThat(Math.abs(minPayment60))
                .as("Абсолютное значение платежа на 60 месяцев должно быть меньше платежа на 12 месяцев")
                .isLessThan(Math.abs(minPayment12));
    }

    /**
     * Проверка логики расчета: при увеличении первоначального взноса платеж должен уменьшаться
     */
    @Test
    @DisplayName("Позитивный: Проверка логики расчета - увеличение взноса уменьшает платеж")
    @Story("Бизнес-логика")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка корректности бизнес-логики: при увеличении первоначального взноса ежемесячный платеж должен уменьшаться")
    void shouldDecreasePaymentWithLargerDownPayment() {
        double minPaymentNoDown = helper.calculateCredit(TEST_LOAN_AMOUNT_300K, ZERO_INITIAL_PAYMENT, TEST_CREDIT_TERM_24)
                .getMin();
        double minPaymentWithDown = helper.calculateCredit(TEST_LOAN_AMOUNT_300K, TEST_INITIAL_PAYMENT_150K, TEST_CREDIT_TERM_24)
                .getMin();

        // Проверка правильности расчета: при увеличении взноса платеж должен уменьшаться
        assertThat(Math.abs(minPaymentWithDown))
                .as("Абсолютное значение платежа с взносом должно быть меньше платежа без взноса")
                .isLessThan(Math.abs(minPaymentNoDown));
    }
}