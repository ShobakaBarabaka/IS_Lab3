package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record BookCreatureRequest(
   @NotBlank(message = "Имя не может быть пустым") @Size(max = 255, message = "Не длиннее 255 символов") String name,
   @NotNull(message = "Координаты обязательны") @Valid CoordinatesDto coordinates,
   @Min(value = 1L, message = "Возраст должен быть больше 0") Integer age,
   @NotNull(message = "Тип существа обязателен") BookCreatureType creatureType,
   Long creatureLocationId,
   @NotNull(message = "Уровень атаки обязателен") @DecimalMin(value = "0", inclusive = false, message = "Уровень атаки должен быть больше 0") Double attackLevel,
   @NotNull(message = "Уровень защиты обязателен") @Min(value = 1L, message = "Уровень защиты должен быть больше 0") Long defenseLevel,
   Long ringId,
   Long version
) {
}
