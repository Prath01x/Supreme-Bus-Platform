package de.route404.ticketshop.api.dto;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public record BuchungDtoOut(
        Integer bookingId,
        String customerId,
        Instant bookingDate,
        BigDecimal totalPrice,
        String status,
        List<BuchungspostenDtoOut> posten
) {
    public BuchungDtoOut(Buchung b) {
        this(
                b.getBuchungId(),
                b.getKundenId(),
                b.getBuchungsdatum(),
                b.getGesamtpreis(),
                b.getBuchungsstatus().name(),
                b.getPosten()
                        .stream()
                        .map(BuchungspostenDtoOut::new)
                        .collect(Collectors.toList())
        );
    }

    public record BuchungspostenDtoOut(
            Integer angebotId,          // ← FEHLTE
            Integer fahrtId,
            BigDecimal einzelpreis,
            BigDecimal rabatt
    ) {
        public BuchungspostenDtoOut(Buchungsposten posten) {
            this(
                    posten.getAngebotId(),
                    posten.getFahrtId(),
                    posten.getEinzelpreis(),
                    posten.getRabattAngewandt()
            );
        }
    }
}
