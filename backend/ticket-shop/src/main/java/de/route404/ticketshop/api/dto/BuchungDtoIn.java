package de.route404.ticketshop.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BuchungDtoIn(
        String customerId,
        List<AngebotItem> angebotsId,
        BigDecimal totalPrice,
        Instant bookingDate,
        String status // Confirmed | Cancelled | Pending
) {
    public record AngebotItem(Integer angebotId) {}
}

