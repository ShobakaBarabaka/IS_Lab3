package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;
import java.time.ZonedDateTime;

public record BookCreatureResponse(
   Long id,
   String name,
   CoordinatesDto coordinates,
   ZonedDateTime creationDate,
   Integer age,
   BookCreatureType creatureType,
   MagicCityResponse creatureLocation,
   Double attackLevel,
   long defenseLevel,
   RingResponse ring,
   Long version
) {
}
