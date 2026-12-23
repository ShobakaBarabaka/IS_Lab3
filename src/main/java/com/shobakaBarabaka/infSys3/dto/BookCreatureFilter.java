package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.BookCreatureType;

public record BookCreatureFilter(String name, BookCreatureType creatureType, String creatureLocationName, String ringName) {
}
