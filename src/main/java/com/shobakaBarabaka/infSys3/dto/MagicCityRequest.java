package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.ZonedDateTime;

public record MagicCityRequest(
   @NotBlank(message = "Название города не может быть пустым") @Size(max = 255, message = "Не длиннее 255 символов") String name,
   @NotNull(message = "Площадь обязательна") @Min(value = 1L, message = "Площадь должна быть больше 0") Integer area,
   @NotNull(message = "Население обязательно") @Min(value = 1L, message = "Население должно быть больше 0") Integer population,
   ZonedDateTime establishmentDate,
   @NotNull(message = "Правитель обязателен") BookCreatureType governor,
   @NotNull(message = "Поле capital обязательно") Boolean capital,
   @Min(value = 1L, message = "Плотность населения должна быть больше 0") Long populationDensity,
   Long version
) {
}
