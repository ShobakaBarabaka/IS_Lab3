package com.shobakaBarabaka.infSys3.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotNull(message = "Введите имя пользователя")
        @Size(min = 3, max = 50, message = "Имя пользователя: от 3 до 50 символов")
        @Pattern(regexp = "[A-Za-z0-9_.-]*",
                message = "Допустимы латинские буквы, цифры, точка, дефис и подчёркивание")
        String username,

        @NotNull(message = "Введите пароль")
        @Size(min = 4, max = 72, message = "Пароль: от 4 до 72 символов")
        String password
) {}