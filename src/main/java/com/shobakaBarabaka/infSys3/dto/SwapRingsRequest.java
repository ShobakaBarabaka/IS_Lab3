package com.shobakaBarabaka.infSys3.dto;

import jakarta.validation.constraints.NotNull;

public record SwapRingsRequest(
   @NotNull(message = "id первого персонажа обязателен") Long firstId, @NotNull(message = "id второго персонажа обязателен") Long secondId
) {
}
