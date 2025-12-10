package ru.pointschool.creditcalculator.helpers;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.pointschool.creditcalculator.clients.CreditCalculatorClient;
import io.restassured.response.Response;
import ru.pointschool.creditcalculator.models.CalculationResult;
import ru.pointschool.creditcalculator.models.CalculationResultResponseBody;

/**
 * Вспомогательный класс для работы с кредитным калькулятором
 * Используется в тестах для упрощения вызовов API
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CalculatorHelper {

    Response response;

    public CalculatorHelper() {
    }

    /**
     * Выполняет расчет кредита и сохраняет ответ в поле response
     *
     * @param loanAmount сумма кредита
     * @param downPayment первоначальный взнос
     * @param termMonths срок кредита в месяцах
     * @return CalculationResult объект с результатами расчета
     */
    public CalculationResult calculateCredit(int loanAmount, int downPayment, int termMonths) {
        this.response = CreditCalculatorClient.calculateCredit(loanAmount, downPayment, termMonths);
        CalculationResultResponseBody respBody = this.response.as(CalculationResultResponseBody.class);
        return respBody.mapTo();
    }

    /**
     * Получает минимальное значение платежа из расчета кредита
     *
     * @param loanAmount сумма кредита
     * @param downPayment первоначальный взнос
     * @param termMonths срок кредита в месяцах
     * @return минимальное значение платежа из диапазона
     */
    public double getMinPaymentValue(int loanAmount, int downPayment, int termMonths) {
        CalculationResult result = calculateCredit(loanAmount, downPayment, termMonths);
        String paymentRange = result.getMonthlyPayment();
        return extractMinPayment(paymentRange);
    }

    /**
     * Вспомогательный метод для извлечения минимального значения платежа из строки диапазона
     * Формат строки: "4 434 - 8 874 ₽" или "-4 434 - -8 874 ₽"
     *
     * @param paymentRange строка с диапазоном платежа
     * @return минимальное значение платежа (может быть отрицательным) или 0, если не удалось распарсить
     */
    public double extractMinPayment(String paymentRange) {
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

