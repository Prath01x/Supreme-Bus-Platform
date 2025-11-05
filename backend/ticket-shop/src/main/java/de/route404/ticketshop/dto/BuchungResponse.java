package de.route404.ticketshop.dto;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.Sitzplatzreservierung;
import de.route404.ticketshop.model.enums.BuchungsStatus;
import de.route404.ticketshop.model.enums.ReservierungsStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for returning booking information to the client.
 * Contains complete booking details including items and seat reservations.
 */
public record BuchungResponse(
        Integer buchungId,
        String kundenId,
        LocalDateTime buchungsdatum,
        BigDecimal gesamtpreis,
        BuchungsStatus status,
        List<BuchungspostenResponse> buchungsposten
) {
    
    /**
     * Nested DTO for booking items in the response.
     */
    public record BuchungspostenResponse(
            Integer postenId,
            Integer fahrtId,
            BigDecimal einzelpreis,
            BigDecimal rabattAngewandt,
            List<SitzplatzResponse> sitzplaetze
    ) {
        
        /**
         * Convert Buchungsposten entity to DTO.
         */
        public static BuchungspostenResponse fromEntity(Buchungsposten posten) {
            List<SitzplatzResponse> sitzplaetze = posten.getSitzplatzreservierungen()
                    .stream()
                    .map(SitzplatzResponse::fromEntity)
                    .collect(Collectors.toList());
            
            return new BuchungspostenResponse(
                    posten.getId(),
                    posten.getFahrtId(),
                    posten.getEinzelpreis(),
                    posten.getRabattAngewandt(),
                    sitzplaetze
            );
        }
    }
    
    /**
     * Nested DTO for seat reservations in the response.
     */
    public record SitzplatzResponse(
            Integer reservierungId,
            String sitzplatznummer,
            ReservierungsStatus status
    ) {
        
        /**
         * Convert Sitzplatzreservierung entity to DTO.
         */
        public static SitzplatzResponse fromEntity(Sitzplatzreservierung reservierung) {
            return new SitzplatzResponse(
                    reservierung.getId(),
                    reservierung.getSitzplatznummer(),
                    reservierung.getStatus()
            );
        }
    }
    
    /**
     * Convert Buchung entity to DTO.
     */
    public static BuchungResponse fromEntity(Buchung buchung) {
        List<BuchungspostenResponse> posten = buchung.getBuchungsposten()
                .stream()
                .map(BuchungspostenResponse::fromEntity)
                .collect(Collectors.toList());
        
        return new BuchungResponse(
                buchung.getId(),
                buchung.getKundenId(),
                buchung.getBuchungsdatum(),
                buchung.getGesamtpreis(),
                buchung.getBuchungsstatus(),
                posten
        );
    }
}
