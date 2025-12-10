package ru.pointschool.creditcalculator.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

/**
 * Модель для десериализации JSON ответа API
 * Содержит поля min и max в виде строк, которые затем преобразуются в CalculationResult
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CalculationResultResponseBody {
    /**
     * Минимальное значение ежемесячного платежа (например: "4 434" или "-4 434")
     */
    @JsonProperty("min")
    private String min;

    /**
     * Максимальное значение ежемесячного платежа (например: "8 874" или "-8 874")
     */
    @JsonProperty("max")
    private String max;

    public CalculationResult mapTo(){
        Integer minValue = parseInteger(this.min);
        Integer maxValue = parseInteger(this.max);
        return CalculationResult.builder()
                .max(maxValue)
                .min(minValue)
                .build();
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            // Убираем пробелы и другие символы, оставляем только цифры и знак минус
            String cleaned = value.replaceAll("[^0-9\\-]", "").replaceAll("\\s", "");
            if (cleaned.isEmpty()) {
                return null;
            }
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
