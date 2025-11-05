package de.route404.ticketshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * DTO for searching available trips (Fahrten).
 * Contains search criteria for finding bus trips.
 */
public record FahrtSucheRequest(
        
        @NotBlank(message = "Startort darf nicht leer sein")
        String startort,
        
        @NotBlank(message = "Zielort darf nicht leer sein")
        String zielort,
        
        @NotNull(message = "Abfahrtsdatum darf nicht null sein")
        LocalDate abfahrtsdatum,
        
        @Positive(message = "Anzahl Passagiere muss positiv sein")
        Integer anzahlPassagiere,
        
        Boolean nurLastMinute  // Optional: Filter for last-minute offers only
) {
    
    /**
     * Constructor with default values.
     */
    public FahrtSucheRequest {
        if (anzahlPassagiere == null) {
            anzahlPassagiere = 1;
        }
        if (nurLastMinute == null) {
            nurLastMinute = false;
        }
    }
}
