package de.route404.ticketshop.api.dto;

import de.route404.ticketshop.model.Buchung;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record BuchungDtoOut(
        Integer bookingId,
        String customerId,
        Instant bookingDate,
        BigDecimal totalPrice,
        String status
) {
    public BuchungDtoOut(Buchung b) {
        this(
                b.getBuchungId(),
                b.getKundenId(),
                b.getBuchungsdatum(),
                b.getGesamtpreis(),
                b.getBuchungsstatus().name()
        );
    }
}

