package de.route404.ticketshop.service;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BuchungService {

    private final BuchungDBAccess buchungDBAccess;
    private final RestTemplate restTemplate;

    @Value("${busflotte.service.url}")
    private String busflotteBaseUrl;

    @Autowired
    public BuchungService(BuchungDBAccess buchungDBAccess, RestTemplate restTemplate) {
        this.buchungDBAccess = buchungDBAccess;
        this.restTemplate = restTemplate;
    }

    // ------------------------------------------------------
    // BUCHUNG ANLEGEN (1 Angebot!)
    // ------------------------------------------------------
    @Transactional
    public Buchung createBooking(String kundenId, Integer angebotId) {

        // --- 1) Angebot laden ---
        String angebotUrl = busflotteBaseUrl + "/api/angebote/" + angebotId;
        AngebotDto angebotDto = restTemplate.getForObject(angebotUrl, AngebotDto.class);

        if (angebotDto == null)
            throw new RuntimeException("Angebot nicht gefunden: " + angebotId);

        if (angebotDto.fahrtId == null)
            throw new RuntimeException("Angebot hat keine Fahrt: " + angebotId);

        // --- 2) Fahrt laden ---
        String fahrtUrl = busflotteBaseUrl + "/api/fahrten/" + angebotDto.fahrtId;
        FahrtDto fahrtDto = restTemplate.getForObject(fahrtUrl, FahrtDto.class);

        if (fahrtDto == null || fahrtDto.grundpreis == null)
            throw new RuntimeException("Fahrt nicht gefunden oder ungültig: " + angebotDto.fahrtId);

        if (buchungDBAccess.existsNonCancelledBooking(kundenId, angebotDto.fahrtId)) {
            throw new IllegalStateException("Diese Fahrt wurde bereits gebucht.");
        }

        // --- 3) Preis berechnen ---
        BigDecimal rabatt = angebotDto.rabattProzent != null
                ? angebotDto.rabattProzent
                : BigDecimal.ZERO;

        BigDecimal preisMitRabatt =
                fahrtDto.grundpreis.multiply(
                        BigDecimal.ONE.subtract(rabatt.divide(BigDecimal.valueOf(100)))
                );

        // --- 4) Buchung erzeugen ---
        Buchung buchung = new Buchung();
        buchung.setKundenId(kundenId);
        buchung.setBuchungsdatum(Instant.now());
        buchung.setBuchungsstatus(Buchungsstatus.Confirmed);
        buchung.setGesamtpreis(preisMitRabatt);

        // --- 5) Buchungsposten ---
        Buchungsposten posten = new Buchungsposten();
        posten.setAngebotId(angebotId);
        posten.setFahrtId(angebotDto.fahrtId);
        posten.setEinzelpreis(preisMitRabatt);
        posten.setRabattAngewandt(rabatt);
        posten.setBuchung(buchung);

        buchung.setPosten(List.of(posten));

        return buchungDBAccess.persist(buchung);
    }

    // ------------------------------------------------------
    // BUCHUNG STORNIEREN
    // ------------------------------------------------------
    @Transactional
    public Buchung storniereBuchung(Integer buchungsId) {

        Buchung buchung = buchungDBAccess.getById(buchungsId);

        if (buchung == null)
            throw new RuntimeException("Buchung mit ID " + buchungsId + " nicht gefunden");

        if (buchung.getBuchungsstatus() == Buchungsstatus.Completed)
            throw new IllegalStateException("Buchung ist bereits abgeschlossen und kann nicht storniert werden.");

        if (buchung.getBuchungsstatus() == Buchungsstatus.Cancelled)
            throw new IllegalStateException("Buchung ist bereits storniert.");

        Integer fahrtId = buchung.getPosten()
                .stream()
                .map(Buchungsposten::getFahrtId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Buchung hat keine fahrt_id."));

        String url = busflotteBaseUrl + "/api/fahrten/" + fahrtId;
        FahrtDto fahrt = restTemplate.getForObject(url, FahrtDto.class);

        if (fahrt == null || fahrt.abfahrtsZeit == null)
            throw new RuntimeException("Fahrt-Details konnten nicht geladen werden.");

        Instant abfahrt = fahrt.abfahrtsZeit
                .atZone(ZoneId.systemDefault())
                .toInstant();

        Instant frist = abfahrt.minus(24, ChronoUnit.HOURS);

        if (Instant.now().isAfter(frist))
            throw new IllegalStateException("Stornierung nicht möglich. Die 24-Stunden-Frist ist abgelaufen.");

        buchung.setBuchungsstatus(Buchungsstatus.Cancelled);
        return buchungDBAccess.persist(buchung);
    }

    public int completeFinishedBookings() {
        List<Buchung> candidates = buchungDBAccess.getOpenForCompletion();

        int updated = 0;
        Instant now = Instant.now();

        for (Buchung b : candidates) {

            // schon storniert/fertig? -> skip (nur zur Sicherheit)
            if (b.getBuchungsstatus() == Buchungsstatus.Cancelled ||
                    b.getBuchungsstatus() == Buchungsstatus.Completed) {
                continue;
            }

            Integer fahrtId = b.getPosten()
                    .stream()
                    .map(Buchungsposten::getFahrtId)
                    .findFirst()
                    .orElse(null);

            if (fahrtId == null) continue;

            FahrtDto fahrt;
            try {
                fahrt = restTemplate.getForObject(
                        busflotteBaseUrl + "/api/fahrten/" + fahrtId,
                        FahrtDto.class
                );
            } catch (Exception ex) {
                // Busflotte down o.ä. -> skip, beim nächsten Lauf wieder
                continue;
            }

            if (fahrt == null) continue;

            LocalDateTime ref = (fahrt.ankunftsZeit != null) ? fahrt.ankunftsZeit : fahrt.abfahrtsZeit;
            if (ref == null) continue;

            Instant tripEnd = ref.atZone(ZoneId.systemDefault()).toInstant();

            if (now.isAfter(tripEnd)) {
                b.setBuchungsstatus(Buchungsstatus.Completed);
                buchungDBAccess.save(b);   // ✅ merge/update
                updated++;
            }
        }

        return updated;
    }

    // ------------------------------------------------------
    // DTOs für REST Calls
    // ------------------------------------------------------
    private static class FahrtDto {
        public LocalDateTime abfahrtsZeit;
        public LocalDateTime ankunftsZeit;
        public BigDecimal grundpreis;
    }

    private static class AngebotDto {
        public Integer fahrtId;
        public BigDecimal rabattProzent;
    }


}

