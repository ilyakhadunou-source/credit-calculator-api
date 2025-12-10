package ru.pointschool.creditcalculator.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigInteger;

/**
 * Модель ответа API кредитного калькулятора
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class CalculationResult {
    /**
     * Минимальное значение ежемесячного платежа (например: "4 434" или "-4 434")
     */
    @JsonProperty("min")
    Integer min;

    /**
     * Максимальное значение ежемесячного платежа (например: "8 874" или "-8 874")
     */
    @JsonProperty("max")
    Integer max;



    /**
     * Получает ежемесячный платеж в формате диапазона (например: "4 434 - 8 874 ₽")
     *
     * @return отформатированная строка с диапазоном платежа
     */
    public String getMonthlyPayment() {
        if (min == null || max == null) {
            return null;
        }
        return min + " - " + max + " ₽";
    }

    /**
     * Получает примечание о расчете
     * В текущей версии API примечание не возвращается, возвращаем стандартное сообщение
     *
     * @return примечание о расчете
     */
    public String getNote() {
        return "Расчет является примерным";
    }
}

