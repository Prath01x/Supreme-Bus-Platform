package de.route404.busflotten.service;

import de.route404.busflotten.model.AngebotDBAccess;
import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.entities.Angebot;
import de.route404.busflotten.model.entities.Fahrt;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AngebotService {

    private final AngebotDBAccess angebotDBAccess;
    private final FahrtDBAccess fahrtDBAccess;

    public AngebotService(AngebotDBAccess angebotDBAccess, FahrtDBAccess fahrtDBAccess) {
        this.angebotDBAccess = angebotDBAccess;
        this.fahrtDBAccess = fahrtDBAccess;
    }

    public Angebot createLastMinuteOffer(Integer fahrtId, String name, String beschreibung,
                                         BigDecimal rabattProzent, LocalDate gueltigBis) {

        // Fahrt abrufen
        Fahrt fahrt = fahrtDBAccess.getById(fahrtId);
        if (fahrt == null) {
            throw new RuntimeException("Fahrt nicht gefunden");
        }

        // Neues Angebot erstellen
        Angebot angebot = new Angebot();
        angebot.setFahrt(fahrt); // <-- Hier die komplette Fahrt setzen
        angebot.setName(name);
        angebot.setBeschreibung(beschreibung);
        angebot.setRabattProzent(rabattProzent);
        angebot.setGueltigBis(gueltigBis);
        angebot.setIstLastMinute(true);

        // Speichern
        return angebotDBAccess.create(angebot);
    }

    public List<Angebot> getLastMinuteOffers() {
        return angebotDBAccess.getAllLastMinute();
    }

    // Hilfsmethode für Standard-Angebot
    public void setFahrtForAngebot(Angebot angebot, Integer fahrtId) {
        if (fahrtId != null) {
            Fahrt fahrt = fahrtDBAccess.getById(fahrtId);
            if (fahrt == null) {
                throw new RuntimeException("Fahrt nicht gefunden");
            }
            angebot.setFahrt(fahrt);
        }
    }
}
