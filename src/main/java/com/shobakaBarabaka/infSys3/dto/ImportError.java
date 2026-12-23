package com.shobakaBarabaka.infSys3.dto;

public record ImportError(int row, String field, String message) {}