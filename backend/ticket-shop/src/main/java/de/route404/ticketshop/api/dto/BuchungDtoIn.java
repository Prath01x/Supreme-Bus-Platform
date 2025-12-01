package de.route404.ticketshop.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record BuchungDtoIn(
        String customerId,
        List<AngebotItem> angebotIds,
        BigDecimal totalPrice,
        String status // Confirmed | Cancelled | Pending
) {
    public record AngebotItem(Integer angebotId) { }
}

