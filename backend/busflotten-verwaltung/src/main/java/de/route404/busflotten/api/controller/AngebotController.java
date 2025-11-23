package de.route404.busflotten.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.route404.busflotten.api.dto.AngebotDtoIn;
import de.route404.busflotten.api.dto.AngebotDtoOut;
import de.route404.busflotten.model.AngebotDBAccess;
import de.route404.busflotten.model.entities.Angebot;
import de.route404.busflotten.service.AngebotService;

@RestController
@RequestMapping("/api/angebote")
public class AngebotController {

    private final AngebotDBAccess angebotDBAccess;
    private final AngebotService angebotService;

    public AngebotController(AngebotDBAccess angebotDBAccess, AngebotService angebotService) {
        this.angebotDBAccess = angebotDBAccess;
        this.angebotService = angebotService;
    }

    // Standard-Angebot erstellen
    @PostMapping
    public ResponseEntity<AngebotDtoOut> create(@RequestBody AngebotDtoIn angebotDtoIn) {
        Angebot angebot = new Angebot();
        angebot.setName(angebotDtoIn.name());
        angebot.setBeschreibung(angebotDtoIn.beschreibung());
        angebot.setRabattProzent(angebotDtoIn.rabattProzent());
        angebot.setGueltigBis(angebotDtoIn.gueltigBis());
        angebot.setIstLastMinute(angebotDtoIn.istLastMinute());

        // Fahrt setzen, falls vorhanden
        if (angebotDtoIn.fahrt() != null) {
            angebotService.setFahrtForAngebot(angebot, angebotDtoIn.fahrt());
        }

        Angebot saved = angebotDBAccess.create(angebot);
        return ResponseEntity.ok(new AngebotDtoOut(saved));
    }

    // Last-Minute-Angebot erstellen
    @PostMapping("/last-minute")
    public ResponseEntity<AngebotDtoOut> createLastMinute(@RequestBody AngebotDtoIn angebotDtoIn) {
        Angebot saved = angebotService.createLastMinuteOffer(
                angebotDtoIn.fahrt(),
                angebotDtoIn.name(),
                angebotDtoIn.beschreibung(),
                angebotDtoIn.rabattProzent(),
                angebotDtoIn.gueltigBis()
        );
        return ResponseEntity.ok(new AngebotDtoOut(saved));
    }

    // Alle Last-Minute-Angebote abrufen
    @GetMapping("/last-minute")
    public ResponseEntity<List<AngebotDtoOut>> getLastMinuteOffers() {
        return ResponseEntity.ok(angebotService.getLastMinuteOffers().stream()
                .map(AngebotDtoOut::new)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AngebotDtoOut> getById(@PathVariable("id") int id) {
        Angebot angebot = angebotDBAccess.getById(id);
        return angebot == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(new AngebotDtoOut(angebot));
    }

    @GetMapping("/all")
    public ResponseEntity<List<AngebotDtoOut>> getAll() {
        return ResponseEntity.ok(angebotDBAccess.getAll().stream().map(AngebotDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        return angebotDBAccess.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
