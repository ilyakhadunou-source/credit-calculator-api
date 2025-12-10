package ru.pointschool.creditcalculator.models;

import lombok.Builder;
import lombok.Data;

/**
 * Бизнес-сущность для запроса расчета кредита
 * Объединяет все параметры кредитного расчета
 */
@Data
@Builder
public class CreditRequest {
    /**
     * Желаемая сумма кредита (100,000 - 500,000 ₽)
     */
    private int desiredLoan;

    /**
     * Первоначальный взнос (0 - 50% от суммы кредита)
     */
    private int initialPayment;

    /**
     * Срок кредита в месяцах (12 - 60 месяцев)
     */
    private int creditTerm;
}

