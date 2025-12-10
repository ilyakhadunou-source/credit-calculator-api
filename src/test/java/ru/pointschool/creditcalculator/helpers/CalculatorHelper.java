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
     * @param loanAmount  сумма кредита
     * @param downPayment первоначальный взнос
     * @param termMonths  срок кредита в месяцах
     * @return CalculationResult объект с результатами расчета
     */
    public CalculationResult calculateCredit(int loanAmount, int downPayment, int termMonths) {
        this.response = CreditCalculatorClient.calculateCredit(loanAmount, downPayment, termMonths);
        CalculationResultResponseBody respBody = this.response.as(CalculationResultResponseBody.class);
        return respBody.mapTo();
    }

}

