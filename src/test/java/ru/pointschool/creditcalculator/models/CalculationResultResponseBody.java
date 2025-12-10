package ru.pointschool.creditcalculator.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

/**
 * @author Dennis Tikhomirov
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
        return CalculationResult.builder()
                .max(this.max)
                .min(this.min)
                .build();
    }
}
