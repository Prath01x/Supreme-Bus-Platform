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

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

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

    @Transactional
    public Buchung storniereBuchung(Integer buchungsId) {

        Buchung buchung = buchungDBAccess.getById(buchungsId);
        if (buchung == null) {
            throw new RuntimeException("Buchung mit ID " + buchungsId + " nicht gefunden");
        }

        if (buchung.getBuchungsstatus() == Buchungsstatus.Cancelled) {
            throw new IllegalStateException("Buchung ist bereits storniert.");
        }

        Integer fahrtId = buchung.getPosten().stream()
                .map(Buchungsposten::getFahrtId)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Buchung hat keine fahrt_id."));

        Instant fruehesteAbfahrt;
        try {
            String url = busflotteBaseUrl + "/api/fahrten/" + fahrtId;

            FahrtDto fahrt = restTemplate.getForObject(url, FahrtDto.class);

            if (fahrt == null || fahrt.getAbfahrtsZeit() == null) {
                throw new RuntimeException("Fahrt-Details konnten nicht geladen werden.");
            }

            fruehesteAbfahrt = fahrt.getAbfahrtsZeit().atZone(ZoneId.systemDefault()).toInstant();

        } catch (Exception e) {
            throw new RuntimeException("Busflotten-Service nicht erreichbar. Stornierung nicht möglich.", e);
        }

        Instant stornoFristEnde = fruehesteAbfahrt.minus(24, ChronoUnit.HOURS);
        Instant jetzt = Instant.now();

        if (jetzt.isAfter(stornoFristEnde)) {
            throw new IllegalStateException("Stornierung nicht möglich. Die 24-Stunden-Frist ist abgelaufen.");
        }

        buchung.setBuchungsstatus(Buchungsstatus.Cancelled);

        return buchungDBAccess.persist(buchung);
    }

    private static class FahrtDto {

        private LocalDateTime abfahrtsZeit;

        public LocalDateTime getAbfahrtsZeit() {
            return abfahrtsZeit;
        }
        public void setAbfahrtsZeit(LocalDateTime abfahrtsZeit) {
            this.abfahrtsZeit = abfahrtsZeit;
        }
    }
}