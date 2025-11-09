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

import de.route404.busflotten.api.dto.FahrzeugDtoIn;
import de.route404.busflotten.api.dto.FahrzeugDtoOut;
import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.entities.Fahrzeug;

@RestController
@RequestMapping("/api/fahrzeuge")
public class FahrzeugController {
    
    private final FahrzeugDBAccess fahrzeugDBAccess;

    public FahrzeugController(FahrzeugDBAccess fahrzeugDBAccess) {
        this.fahrzeugDBAccess = fahrzeugDBAccess;
    }

    @PostMapping("/create")
    public ResponseEntity<FahrzeugDtoOut> create(@RequestBody FahrzeugDtoIn fahrzeugDtoIn) {
        Fahrzeug fahrzeug = new Fahrzeug();
        fahrzeug.setKennzeichen(fahrzeugDtoIn.kennzeichen());
        fahrzeug.setModell(fahrzeugDtoIn.modell());
        fahrzeug.setSitze(fahrzeugDtoIn.sitze());
        fahrzeug.setAusstattung(fahrzeugDtoIn.ausstattung());

        Fahrzeug saved = fahrzeugDBAccess.create(fahrzeug);
        return ResponseEntity.ok(new FahrzeugDtoOut(saved));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<FahrzeugDtoOut> getById(@PathVariable int id) {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(id);
        return fahrzeug == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(new FahrzeugDtoOut(fahrzeug));
    }

    @GetMapping("/all")
    public ResponseEntity<List<FahrzeugDtoOut>> getAll() {
        return ResponseEntity.ok(fahrzeugDBAccess.getAll().stream().map(FahrzeugDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        return fahrzeugDBAccess.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
