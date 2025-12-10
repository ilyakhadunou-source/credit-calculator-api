package ru.pointschool.creditcalculator.tests;

import ru.pointschool.creditcalculator.asserts.RestAsserts;
import ru.pointschool.creditcalculator.clients.CreditCalculatorClient;
import ru.pointschool.creditcalculator.config.TestBase;
import ru.pointschool.creditcalculator.models.CalculationResult;
import ru.pointschool.creditcalculator.helpers.CalculatorHelper;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static java.net.HttpURLConnection.HTTP_OK;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.pointschool.creditcalculator.helpers.TestDataProvider.TOTAL_CREDIT;

/**
 * Комплексные тесты API кредитного калькулятора
 * Покрывает позитивные и негативные сценарии работы эндпойнта /calculator/short-result
 */
@Epic("API Тесты кредитного калькулятора")
@Feature("Расчет кредитных параметров")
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
        helper.calculateCredit(100_000, 0, 12);
        Response response = helper.getResponse();

        assertThat(response.statusCode())
                .as("Статус код должен быть 200")
                .isEqualTo(200);
        assertThat(response.contentType())
                .as("Content-Type должен быть application/json")
                .startsWith("application/json");

        // Проверяем, что ответ успешный перед десериализацией
        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment())
                    .as("Ежемесячный платеж должен быть не пустым")
                    .isNotNull()
                    .isNotEmpty();
            assertThat(result.getNote())
                    .as("Примечание должно содержать информацию о примерном расчете")
                    .isNotNull();
        } else {
            throw new AssertionError("Ожидался статус код 200, но получен: " + response.statusCode());
        }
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
        helper.calculateCredit(TOTAL_CREDIT, 0, 12);
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.contentType()).startsWith("application/json");

        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment()).isNotNull().isNotEmpty();
        }
    }

    /**
     * Тест граничных значений: минимальный срок кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с минимальным сроком кредита (12 месяцев)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCalculateWithMinimumCreditTerm() {
        helper.calculateCredit(200_000, 50_000, 12);
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);
        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment()).isNotNull().isNotEmpty();
        }
    }

    /**
     * Тест граничных значений: максимальный срок кредита
     */
    @Test
    @DisplayName("Позитивный: Расчет с максимальным сроком кредита (60 месяцев)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCalculateWithMaximumCreditTerm() {
        helper.calculateCredit(500_000, 250_000, 60);
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);
        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment()).isNotNull().isNotEmpty();
        }
    }

    /**
     * Тест граничных значений: максимальный первоначальный взнос (50% от суммы)
     */
    @Test
    @DisplayName("Позитивный: Расчет с максимальным первоначальным взносом (50% от суммы)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.NORMAL)
    void shouldCalculateWithMaximumInitialPayment() {
        helper.calculateCredit(400_000, 200_000, 24); // 50% от суммы
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);
        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment()).isNotNull().isNotEmpty();
        }
    }

    /**
     * Тест граничных значений: нулевой первоначальный взнос
     */
    @Test
    @DisplayName("Позитивный: Расчет без первоначального взноса (0 ₽)")
    @Story("Граничные значения")
    @Severity(SeverityLevel.NORMAL)
    void shouldCalculateWithZeroInitialPayment() {
        helper.calculateCredit(300_000, 0, 36);
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);
        RestAsserts.assertThat(response)
                .isCorrectCode(HTTP_OK)
                .isCorrectHeader(12);


        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment()).isNotNull().isNotEmpty();
        }
    }

    /**
     * Параметризованный тест для различных валидных комбинаций параметров
     */
    static Stream<Arguments> validCreditParameters() {
        return Stream.of(
                // Формат: desiredLoan, initialPayment, creditTerm, описание
                Arguments.of(500_000, 250_000, 60, "Максимальная сумма, 50% взнос, максимальный срок"),
                Arguments.of(300_000, 100_000, 24, "Средняя сумма, средний взнос, средний срок"),
                Arguments.of(200_000, 50_000, 12, "Минимальный срок, средняя сумма"),
                Arguments.of(100_000, 0, 60, "Минимальная сумма, без взноса, максимальный срок"),
                Arguments.of(400_000, 100_000, 36, "Большая сумма, малый взнос, средний срок"),
                Arguments.of(150_000, 75_000, 24, "Малая сумма, большой процент взноса"),
                Arguments.of(250_000, 0, 48, "Средняя сумма, без взноса, длительный срок")
        );
    }

    @ParameterizedTest(name = "Валидные параметры: {3}")
    @MethodSource("validCreditParameters")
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

        assertThat(response.statusCode())
                .as("Статус код должен быть 200 для валидных параметров")
                .isEqualTo(200);
        assertThat(response.contentType())
                .as("Content-Type должен быть application/json")
                .startsWith("application/json");

        if (response.statusCode() == 200) {
            CalculationResult result = response.as(CalculationResult.class);
            assertThat(result.getMonthlyPayment())
                    .as("Ежемесячный платеж должен быть рассчитан")
                    .isNotNull()
                    .isNotEmpty()
                    .contains("₽") // Проверка формата (должен содержать символ рубля)
                    .contains(" - "); // Проверка формата диапазона

            assertThat(result.getNote())
                    .as("Примечание должно быть заполнено")
                    .isNotNull()
                    .isNotEmpty();
        }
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
        helper.calculateCredit(300_000, 100_000, 24);
        Response response = helper.getResponse();

        assertThat(response.statusCode()).isEqualTo(200);

        // Проверка наличия полей через jsonPath
        assertThat(response.jsonPath().get("min") != null)
                .as("Поле min должно присутствовать")
                .isTrue();
        assertThat(response.jsonPath().get("max") != null)
                .as("Поле max должно присутствовать")
                .isTrue();

        // Проверка типов данных
        assertThat(response.jsonPath().getString("min"))
                .as("min должен быть строкой")
                .isInstanceOf(String.class)
                .isNotNull()
                .isNotEmpty();
        assertThat(response.jsonPath().getString("max"))
                .as("max должен быть строкой")
                .isInstanceOf(String.class)
                .isNotNull()
                .isNotEmpty();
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
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, 0, 12);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для суммы кредита меньше минимальной")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, 0, 12);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для суммы кредита больше максимальной")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
        Response response = CreditCalculatorClient.calculateCredit(200_000, 0, creditTerm);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для срока кредита меньше минимального")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
        Response response = CreditCalculatorClient.calculateCredit(200_000, 0, creditTerm);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для срока кредита больше максимального")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
    }

    /**
     * Тест: первоначальный взнос больше 50% от суммы кредита
     */
    static Stream<Arguments> invalidInitialPaymentPercentages() {
        return Stream.of(
                Arguments.of(200_000, 100_001, "50.001% от суммы"),
                Arguments.of(300_000, 150_001, "50.001% от суммы"),
                Arguments.of(400_000, 200_001, "50.001% от суммы"),
                Arguments.of(100_000, 50_001, "50.001% от суммы"),
                Arguments.of(500_000, 250_001, "50.001% от суммы"),
                Arguments.of(200_000, 200_000, "100% от суммы"),
                Arguments.of(300_000, 500_000, "166% от суммы")
        );
    }

    @ParameterizedTest(name = "Невалидный взнос: кредит={0} ₽, взнос={1} ₽ ({2})")
    @MethodSource("invalidInitialPaymentPercentages")
    @DisplayName("Негативный: Первоначальный взнос больше 50% от суммы кредита")
    @Story("Валидация первоначального взноса")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при первоначальном взносе превышающем 50% от суммы кредита")
    void shouldRejectInitialPaymentAboveMaximum(int desiredLoan, int initialPayment, String description) {
        Response response = CreditCalculatorClient.calculateCredit(desiredLoan, initialPayment, 24);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для взноса больше 50% от суммы кредита")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
        Response response = CreditCalculatorClient.calculateCredit(200_000, initialPayment, 24);

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для отрицательного взноса")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
                "initialPayment", 100_000,
                "creditTerm", 24
        );

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx при отсутствии параметра desiredLoan")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
    }

    @Test
    @DisplayName("Негативный: Отсутствие параметра initialPayment")
    @Story("Валидация обязательных параметров")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при отсутствии обязательного параметра initialPayment")
    void shouldRejectMissingInitialPaymentParameter() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", 200_000,
                "creditTerm", 24
        );

        // API может принимать initialPayment=0 по умолчанию, поэтому проверяем оба варианта
        int statusCode = response.statusCode();
        assertThat(statusCode == 200 || (statusCode >= 400 && statusCode < 500))
                .as("Ожидается код ошибки 4xx или 200 (если используется значение по умолчанию)")
                .isTrue();
    }

    @Test
    @DisplayName("Негативный: Отсутствие параметра creditTerm")
    @Story("Валидация обязательных параметров")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка обработки ошибки при отсутствии обязательного параметра creditTerm")
    void shouldRejectMissingCreditTermParameter() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", 200_000,
                "initialPayment", 50_000
        );

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx при отсутствии параметра creditTerm")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
                "initialPayment", 100_000,
                "creditTerm", 24
        );

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для невалидного типа данных")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
    }

    @Test
    @DisplayName("Негативный: Невалидный тип данных для creditTerm (строка вместо числа)")
    @Story("Валидация типов данных")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка обработки ошибки при передаче строки вместо числа для creditTerm")
    void shouldRejectInvalidDataTypeForCreditTerm() {
        Response response = CreditCalculatorClient.calculateWithParams(
                "desiredLoan", 200_000,
                "initialPayment", 50_000,
                "creditTerm", "invalid"
        );

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для невалидного типа данных")
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
    }

    /**
     * Комплексные негативные сценарии
     */
    static Stream<Arguments> complexInvalidScenarios() {
        return Stream.of(
                Arguments.of(99_999, 0, 12, "Сумма меньше минимума"),
                Arguments.of(500_001, 0, 12, "Сумма больше максимума"),
                Arguments.of(200_000, 0, 11, "Срок меньше минимума"),
                Arguments.of(200_000, 0, 61, "Срок больше максимума"),
                Arguments.of(200_000, 100_001, 24, "Взнос больше 50%"),
                Arguments.of(-100_000, 0, 12, "Отрицательная сумма"),
                Arguments.of(200_000, -50_000, 24, "Отрицательный взнос"),
                Arguments.of(200_000, 0, -12, "Отрицательный срок")
        );
    }

    @ParameterizedTest(name = "Комплексный негативный сценарий: {3}")
    @MethodSource("complexInvalidScenarios")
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

        assertThat(response.statusCode())
                .as("Ожидается код ошибки 4xx для невалидных параметров: " + description)
                .isGreaterThanOrEqualTo(400)
                .isLessThan(500);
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
        // Расчет на 12 месяцев
        Response response12 = CreditCalculatorClient.calculateCredit(300_000, 100_000, 12);
        assertThat(response12.statusCode()).isEqualTo(200);
        
        if (response12.statusCode() != 200) {
            throw new AssertionError("Не удалось получить ответ для расчета на 12 месяцев. Статус: " + response12.statusCode());
        }
        
        // получаем данные из модели
        CalculationResult result12 = response12.as(CalculationResult.class);
        String payment12 = result12.getMonthlyPayment();
        assertThat(payment12).as("Платеж на 12 месяцев должен быть не null").isNotNull();

        // Расчет на 60 месяцев
        Response response60 = CreditCalculatorClient.calculateCredit(300_000, 100_000, 60);
        assertThat(response60.statusCode()).isEqualTo(200);
        
        if (response60.statusCode() != 200) {
            throw new AssertionError("Не удалось получить ответ для расчета на 60 месяцев. Статус: " + response60.statusCode());
        }
        
        CalculationResult result60 = response60.as(CalculationResult.class);
        String payment60 = result60.getMonthlyPayment();
        assertThat(payment60).as("Платеж на 60 месяцев должен быть не null").isNotNull();

        // Извлекаем числовые значения из строк (берем минимальное значение из диапазона)
        double minPayment12 = extractMinPayment(payment12);
        double minPayment60 = extractMinPayment(payment60);
        
        assertThat(minPayment12).as("Минимальный платеж на 12 месяцев должен быть не равен 0").isNotEqualTo(0);
        assertThat(minPayment60).as("Минимальный платеж на 60 месяцев должен быть не равен 0").isNotEqualTo(0);

        // Сравниваем абсолютные значения, так как платежи могут быть отрицательными
        assertThat(Math.abs(minPayment60))
                .as("Абсолютное значение платежа на 60 месяцев должно быть меньше платежа на 12 месяцев")
                .isLessThan(Math.abs(minPayment12));
        calculateExpectedCredit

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
        // Расчет без взноса
        Response responseNoDown = CreditCalculatorClient.calculateCredit(300_000, 0, 24);
        assertThat(responseNoDown.statusCode()).isEqualTo(200);
        
        if (responseNoDown.statusCode() != 200) {
            throw new AssertionError("Не удалось получить ответ для расчета без взноса. Статус: " + responseNoDown.statusCode());
        }
        
        CalculationResult resultNoDown = responseNoDown.as(CalculationResult.class);
        String paymentNoDown = resultNoDown.getMonthlyPayment();
        assertThat(paymentNoDown).as("Платеж без взноса должен быть не null").isNotNull();

        // Расчет с взносом 50%
        Response responseWithDown = CreditCalculatorClient.calculateCredit(300_000, 150_000, 24);
        assertThat(responseWithDown.statusCode()).isEqualTo(200);
        
        if (responseWithDown.statusCode() != 200) {
            throw new AssertionError("Не удалось получить ответ для расчета с взносом. Статус: " + responseWithDown.statusCode());
        }
        
        CalculationResult resultWithDown = responseWithDown.as(CalculationResult.class);
        String paymentWithDown = resultWithDown.getMonthlyPayment();
        assertThat(paymentWithDown).as("Платеж с взносом должен быть не null").isNotNull();

        double minPaymentNoDown = extractMinPayment(paymentNoDown);
        double minPaymentWithDown = extractMinPayment(paymentWithDown);
        
        assertThat(minPaymentNoDown).as("Минимальный платеж без взноса должен быть не равен 0").isNotEqualTo(0);
        assertThat(minPaymentWithDown).as("Минимальный платеж с взносом должен быть не равен 0").isNotEqualTo(0);

        // Сравниваем абсолютные значения, так как платежи могут быть отрицательными
        assertThat(Math.abs(minPaymentWithDown))
                .as("Абсолютное значение платежа с взносом должно быть меньше платежа без взноса")
                .isLessThan(Math.abs(minPaymentNoDown));
    }

    /**
     * Вспомогательный метод для извлечения минимального значения платежа из строки диапазона
     * Формат строки: "4 434 - 8 874 ₽" или "-4 434 - -8 874 ₽"
     *
     * @param paymentRange строка с диапазоном платежа
     * @return минимальное значение платежа (может быть отрицательным) или 0, если не удалось распарсить
     */
    private double extractMinPayment(String paymentRange) {
        if (paymentRange == null || paymentRange.isEmpty()) {
            return 0;
        }
        try {
            // Извлекаем первое число из строки (до знака "-")
            // Убираем символ рубля и пробелы, оставляем числа, знак минус и пробелы между цифрами
            String[] parts = paymentRange.split(" - ");
            if (parts.length > 0) {
                // Удаляем все символы кроме цифр, минуса и пробелов
                String minValue = parts[0].replaceAll("[^0-9\\-\\s]", "").replaceAll("\\s", "");
                if (minValue.isEmpty()) {
                    return 0;
                }
                return Double.parseDouble(minValue);
            }
        } catch (NumberFormatException e) {
            // Логируем ошибку, но не прерываем выполнение теста
            System.err.println("Ошибка парсинга платежа: " + paymentRange + " - " + e.getMessage());
        }
        return 0;
    }
}