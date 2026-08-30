package com.example.booking.dto;

import java.math.BigDecimal;

public record ResourceResponse(
        Long id,
        String name,
        String type,
        String description,
        boolean available,
        BigDecimal pricePerDay
) {
}