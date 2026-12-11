package com.dubin.labs.dto;

public record ErrorResponse(
        String code,
        String message
) {
}