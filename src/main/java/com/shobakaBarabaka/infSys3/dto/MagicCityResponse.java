package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import java.time.ZonedDateTime;

public record MagicCityResponse(
   Long id, String name, int area, int population, ZonedDateTime establishmentDate, BookCreatureType governor, Boolean capital, Long populationDensity, Long version
) {
}
