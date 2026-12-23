package com.shobakaBarabaka.infSys3.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RingRequest(
   @NotBlank(message = "Название кольца не может быть пустым") @Size(max = 255, message = "Не длиннее 255 символов") String name,
   @NotNull(message = "Вес обязателен") @DecimalMin(value = "0", inclusive = false, message = "Вес должен быть больше 0") Double weight,
   Long version
) {
}
