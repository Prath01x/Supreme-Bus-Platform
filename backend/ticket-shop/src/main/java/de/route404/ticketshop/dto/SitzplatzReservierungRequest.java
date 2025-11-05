package de.route404.ticketshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for requesting a seat reservation.
 * Used when adding seat reservations to an existing booking item.
 */
public record SitzplatzReservierungRequest(
        
        @NotNull(message = "Buchungsposten-ID darf nicht null sein")
        Integer buchungspostenId,
        
        @NotBlank(message = "Sitzplatznummer darf nicht leer sein")
        String sitzplatznummer
) {}
