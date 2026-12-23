package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ImportCreatureRecord(
        @NotBlank(message = "Имя не может быть пустым")
        @Size(max = 255, message = "Не длиннее 255 символов")
        String name,

        @NotNull(message = "Координаты обязательны")
        @Valid
        CoordinatesDto coordinates,

        @Min(value = 1, message = "Возраст должен быть больше 0")
        Integer age,

        @NotNull(message = "Тип существа обязателен")
        BookCreatureType creatureType,

        @Valid
        MagicCityRequest creatureLocation,

        @NotNull(message = "Уровень атаки обязателен")
        @DecimalMin(value = "0", inclusive = false, message = "Уровень атаки должен быть больше 0")
        Double attackLevel,

        @NotNull(message = "Уровень защиты обязателен")
        @Min(value = 1, message = "Уровень защиты должен быть больше 0")
        Long defenseLevel,

        @Valid
        RingRequest ring
) {}