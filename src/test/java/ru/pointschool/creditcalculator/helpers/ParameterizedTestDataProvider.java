package ru.pointschool.creditcalculator.helpers;

import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static ru.pointschool.creditcalculator.helpers.TestDataProvider.*;

/**
 * Провайдер данных для параметризованных тестов
 * Содержит методы, генерирующие тестовые данные для различных сценариев
 */
public class ParameterizedTestDataProvider {

    /**
     * Генерирует данные для позитивных тестов с валидными комбинациями параметров
     *
     * @return Stream с аргументами для параметризованных тестов
     */
    public static Stream<Arguments> validCreditParameters() {
        return Stream.of(
                // Формат: desiredLoan, initialPayment, creditTerm, описание
                Arguments.of(MAX_LOAN_AMOUNT, TEST_INITIAL_PAYMENT_250K, MAX_CREDIT_TERM, "Максимальная сумма, 50% взнос, максимальный срок"),
                Arguments.of(TEST_LOAN_AMOUNT_300K, TEST_INITIAL_PAYMENT_100K, TEST_CREDIT_TERM_24, "Средняя сумма, средний взнос, средний срок"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, TEST_INITIAL_PAYMENT_50K, MIN_CREDIT_TERM, "Минимальный срок, средняя сумма"),
                Arguments.of(MIN_LOAN_AMOUNT, ZERO_INITIAL_PAYMENT, MAX_CREDIT_TERM, "Минимальная сумма, без взноса, максимальный срок"),
                Arguments.of(TEST_LOAN_AMOUNT_400K, TEST_INITIAL_PAYMENT_100K, TEST_CREDIT_TERM_36, "Большая сумма, малый взнос, средний срок"),
                Arguments.of(TEST_LOAN_AMOUNT_150K, TEST_INITIAL_PAYMENT_75K, TEST_CREDIT_TERM_24, "Малая сумма, большой процент взноса"),
                Arguments.of(TEST_LOAN_AMOUNT_250K, ZERO_INITIAL_PAYMENT, TEST_CREDIT_TERM_48, "Средняя сумма, без взноса, длительный срок")
        );
    }

    /**
     * Генерирует данные для негативных тестов с невалидными процентами первоначального взноса
     *
     * @return Stream с аргументами для параметризованных тестов
     */
    public static Stream<Arguments> invalidInitialPaymentPercentages() {
        return Stream.of(
                Arguments.of(TEST_LOAN_AMOUNT_200K, 100_001, "50.001% от суммы"),
                Arguments.of(TEST_LOAN_AMOUNT_300K, 150_001, "50.001% от суммы"),
                Arguments.of(TEST_LOAN_AMOUNT_400K, 200_001, "50.001% от суммы"),
                Arguments.of(MIN_LOAN_AMOUNT, 50_001, "50.001% от суммы"),
                Arguments.of(MAX_LOAN_AMOUNT, 250_001, "50.001% от суммы"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, TEST_LOAN_AMOUNT_200K, "100% от суммы"),
                Arguments.of(TEST_LOAN_AMOUNT_300K, 500_000, "166% от суммы")
        );
    }

    /**
     * Генерирует данные для комплексных негативных сценариев
     *
     * @return Stream с аргументами для параметризованных тестов
     */
    public static Stream<Arguments> complexInvalidScenarios() {
        return Stream.of(
                Arguments.of(INVALID_LOAN_BELOW_MIN, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM, "Сумма меньше минимума"),
                Arguments.of(INVALID_LOAN_ABOVE_MAX, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM, "Сумма больше максимума"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, ZERO_INITIAL_PAYMENT, INVALID_CREDIT_TERM_BELOW_MIN, "Срок меньше минимума"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, ZERO_INITIAL_PAYMENT, INVALID_CREDIT_TERM_ABOVE_MAX, "Срок больше максимума"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, 100_001, TEST_CREDIT_TERM_24, "Взнос больше 50%"),
                Arguments.of(-100_000, ZERO_INITIAL_PAYMENT, MIN_CREDIT_TERM, "Отрицательная сумма"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, -50_000, TEST_CREDIT_TERM_24, "Отрицательный взнос"),
                Arguments.of(TEST_LOAN_AMOUNT_200K, ZERO_INITIAL_PAYMENT, -12, "Отрицательный срок")
        );
    }
}

