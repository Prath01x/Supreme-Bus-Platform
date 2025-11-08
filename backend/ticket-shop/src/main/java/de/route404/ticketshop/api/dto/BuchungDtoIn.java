package de.route404.ticketshop.api.dto;

import java.math.BigDecimal;

public record BuchungDtoIn(
        String customerId,
        BigDecimal totalPrice,
        String status // Confirmed | Cancelled | Pending
) {}

