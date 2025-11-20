package de.route404.busflotten.api.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import de.route404.busflotten.api.dto.FahrtDtoIn;
import de.route404.busflotten.api.dto.FahrtDtoOut;
import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Fahrt;
import de.route404.busflotten.model.entities.Fahrzeug;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.service.FahrtService;

@RestController
@RequestMapping("/api/fahrten")
public class FahrtController {

    private final FahrtDBAccess fahrtDBAccess;
    private final FahrzeugDBAccess fahrzeugDBAccess;
    private final HaltestelleDBAccess haltestelleDBAccess;
    private final FahrtService fahrtService;

    public FahrtController(FahrtDBAccess fahrtDBAccess, FahrzeugDBAccess fahrzeugDBAccess,
                           HaltestelleDBAccess haltestelleDBAccess, FahrtService fahrtService) {
        this.fahrtDBAccess = fahrtDBAccess;
        this.fahrzeugDBAccess = fahrzeugDBAccess;
        this.haltestelleDBAccess = haltestelleDBAccess;
        this.fahrtService = fahrtService;
    }

    @PostMapping
    public ResponseEntity<FahrtDtoOut> create(@RequestBody FahrtDtoIn fahrtDtoIn) {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(fahrtDtoIn.fahrzeugId());
        Haltestelle startHaltestelle = haltestelleDBAccess.getById(fahrtDtoIn.startHaltestelleId());
        Haltestelle zielHaltestelle = haltestelleDBAccess.getById(fahrtDtoIn.zielHaltestelleId());

        if (fahrzeug == null || startHaltestelle == null || zielHaltestelle == null) {
            return ResponseEntity.badRequest().build();
        }

        Fahrt fahrt = new Fahrt();
        fahrt.setFahrzeug(fahrzeug);
        fahrt.setStartHaltestelle(startHaltestelle);
        fahrt.setZielHaltestelle(zielHaltestelle);
        fahrt.setAbfahrtsZeit(fahrtDtoIn.abfahrtsZeit());
        fahrt.setAnkunftsZeit(fahrtDtoIn.ankunftsZeit());
        fahrt.setGrundpreis(fahrtDtoIn.grundpreis());
        fahrt.setIstAktiv(fahrtDtoIn.istAktiv());

        Fahrt saved = fahrtDBAccess.create(fahrt);
        return ResponseEntity.ok(new FahrtDtoOut(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FahrtDtoOut> getById(@PathVariable("id") int id) {
        Fahrt fahrt = fahrtDBAccess.getById(id);
        return fahrt == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(new FahrtDtoOut(fahrt));
    }

    @GetMapping("/all")
    public ResponseEntity<List<FahrtDtoOut>> getAll() {
        return ResponseEntity.ok(fahrtService.getAllFahrten());
    }

    @GetMapping("/search")
    public ResponseEntity<List<FahrtDtoOut>> search(
            @RequestParam(name = "fahrzeugId", required = false) Integer fahrzeugId,
            @RequestParam(name = "startHaltestelleId", required = false) Integer startHaltestelleId,
            @RequestParam(name = "zielHaltestelleId", required = false) Integer zielHaltestelleId,
            @RequestParam(name = "abfahrtsZeitVon", required = false) LocalDateTime abfahrtsZeitVon,
            @RequestParam(name = "abfahrtsZeitBis", required = false) LocalDateTime abfahrtsZeitBis,
            @RequestParam(name = "ankunftsZeitVon", required = false) LocalDateTime ankunftsZeitVon,
            @RequestParam(name = "ankunftsZeitBis", required = false) LocalDateTime ankunftsZeitBis,
            @RequestParam(name = "grundpreisVon", required = false) BigDecimal grundpreisVon,
            @RequestParam(name = "grundpreisBis", required = false) BigDecimal grundpreisBis,
            @RequestParam(name = "istAktiv", required = false) Boolean istAktiv
    ) {
        List<Fahrt> result = fahrtDBAccess.search(fahrzeugId,
            startHaltestelleId, zielHaltestelleId,
            abfahrtsZeitVon, abfahrtsZeitBis,
            ankunftsZeitVon, ankunftsZeitBis,
            grundpreisVon, grundpreisBis, istAktiv);
        return ResponseEntity.ok(result.stream().map(FahrtDtoOut::new).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<FahrtDtoOut> update(@PathVariable("id") int id, @RequestBody FahrtDtoIn fahrtDtoIn) {
        Fahrt existing = fahrtDBAccess.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(fahrtDtoIn.fahrzeugId());
        Haltestelle startHaltestelle = haltestelleDBAccess.getById(fahrtDtoIn.startHaltestelleId());
        Haltestelle zielHaltestelle = haltestelleDBAccess.getById(fahrtDtoIn.zielHaltestelleId());
        if (fahrzeug == null || startHaltestelle == null || zielHaltestelle == null) {
            return ResponseEntity.badRequest().build();
        }

        existing.setFahrzeug(fahrzeug);
        existing.setStartHaltestelle(startHaltestelle);
        existing.setZielHaltestelle(zielHaltestelle);
        existing.setAbfahrtsZeit(fahrtDtoIn.abfahrtsZeit());
        existing.setAnkunftsZeit(fahrtDtoIn.ankunftsZeit());
        existing.setGrundpreis(fahrtDtoIn.grundpreis());
        existing.setIstAktiv(fahrtDtoIn.istAktiv());

        Fahrt updated = fahrtDBAccess.update(existing);
        return ResponseEntity.ok(new FahrtDtoOut(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        return fahrtDBAccess.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}