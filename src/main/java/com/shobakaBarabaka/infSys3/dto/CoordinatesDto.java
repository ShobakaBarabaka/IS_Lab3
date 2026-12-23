package com.shobakaBarabaka.infSys3.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CoordinatesDto(
   @NotNull(message = "x обязателен") @DecimalMin(value = "-943", inclusive = false, message = "x должен быть больше -943") Double x,
   @NotNull(message = "y обязателен") @Min(value = -521L, message = "y должен быть больше -522") Long y
) {
}
