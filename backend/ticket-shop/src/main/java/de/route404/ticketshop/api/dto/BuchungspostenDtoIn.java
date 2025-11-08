package de.route404.ticketshop.api.dto;

import java.math.BigDecimal;

public record BuchungspostenDtoIn(
        Integer bookingId,
        Integer rideId,
        BigDecimal unitPrice,
        BigDecimal discountApplied
) {}
