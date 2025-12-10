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

    CreditCalculatorClient creditCalculatorClient;

    public CalculatorHelper() {
        this.creditCalculatorClient = new CreditCalculatorClient();
    }

    public static CalculatorHelper create(){
        return new CalculatorHelper();
    }

    /**
     * Выполняет расчет кредита и сохраняет ответ
     *
     * @param loanAmount сумма кредита
     * @param downPayment первоначальный взнос
     * @param termMonths срок кредита в месяцах
     */
    public CalculationResult calculateCredit(int loanAmount, int downPayment, int termMonths) {
        CalculationResultResponseBody respBody =  this.creditCalculatorClient.calculateCredit(loanAmount, downPayment, termMonths);
        return respBody.mapTo();
    }


    public CalculationResult calculateExpectedCredit(int loanAmount, int downPayment, int termMonths){

    }
}

