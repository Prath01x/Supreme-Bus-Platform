package de.route404.ticketshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO for creating a new booking (Buchung).
 * Contains customer information and list of booking items.
 */
public record BuchungRequest(
        
        @NotBlank(message = "Kunden-ID darf nicht leer sein")
        String kundenId,
        
        @NotEmpty(message = "Mindestens ein Buchungsposten erforderlich")
        @Valid
        List<BuchungspostenRequest> buchungsposten
) {
    
    /**
     * Nested DTO for booking items within a booking request.
     */
    public record BuchungspostenRequest(
            
            @NotNull(message = "Fahrt-ID darf nicht null sein")
            Integer fahrtId,
            
            List<String> sitzplaetze  // Optional: List of seat numbers to reserve
    ) {}
}
