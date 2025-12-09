package ru.pointschool.creditcalculator.helpers;

import ru.pointschool.creditcalculator.clients.CreditCalculatorClient;
import io.restassured.response.Response;

/**
 * Вспомогательный класс для работы с кредитным калькулятором
 * Используется в тестах для упрощения вызовов API
 */
public class CalculatorHelper {

    private Response response;

    /**
     * Выполняет расчет кредита и сохраняет ответ
     *
     * @param loanAmount сумма кредита
     * @param downPayment первоначальный взнос
     * @param termMonths срок кредита в месяцах
     */
    public void calculateCredit(int loanAmount, int downPayment, int termMonths) {
        this.response = CreditCalculatorClient.calculateCredit(loanAmount, downPayment, termMonths);
    }

    /**
     * Возвращает последний сохраненный ответ
     *
     * @return Response объект
     */
    public Response getResponse() {
        return response;
    }
}

