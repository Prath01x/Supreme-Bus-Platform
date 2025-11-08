package de.route404.ticketshop.api.dto;

import de.route404.ticketshop.model.Buchungsposten;

import java.math.BigDecimal;

public record BuchungspostenDtoOut(
        Integer postenId,
        Integer bookingId,
        Integer rideId,
        BigDecimal unitPrice,
        BigDecimal discountApplied
) {
    public BuchungspostenDtoOut(Buchungsposten p) {
        this(
                p.getPostenId(),
                p.getBuchung() != null ? p.getBuchung().getBuchungId() : null,
                p.getFahrtId(),
                p.getEinzelpreis(),
                p.getRabattAngewandt()
        );
    }
}

