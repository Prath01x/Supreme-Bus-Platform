package de.route404.ticketshop.api.dto;

import de.route404.ticketshop.model.Versandprotokoll;

import java.time.Instant;
import java.time.LocalDateTime;

public record VersandprotokollDtoOut(
        Integer logId,
        Integer bookingId,
        String ticketNumber,
        Instant shippedDateTime,
        String shippedAddress
) {
    public VersandprotokollDtoOut(Versandprotokoll v) {
        this(
                v.getLogId(),
                v.getBuchung() != null ? v.getBuchung().getBuchungId() : null,
                v.getTicketnummer(),
                v.getVersandDatumZeit(),
                v.getVersandAdresse()
        );
    }
}

