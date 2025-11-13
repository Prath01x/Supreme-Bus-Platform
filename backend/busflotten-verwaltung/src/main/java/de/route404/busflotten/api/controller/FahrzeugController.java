package de.route404.busflotten.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    
    @GetMapping("/get/{id}")
    public ResponseEntity<FahrzeugDtoOut> getById(@PathVariable("id") int id) {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(id);
        return fahrzeug == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(new FahrzeugDtoOut(fahrzeug));
    }

    @GetMapping("/all")
    public ResponseEntity<List<FahrzeugDtoOut>> getAll() {
        return ResponseEntity.ok(fahrzeugDBAccess.getAll().stream().map(FahrzeugDtoOut::new).toList());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        return fahrzeugDBAccess.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<FahrzeugDtoOut> update(@PathVariable("id") int id,
                                                 @RequestBody FahrzeugDtoIn fahrzeugDtoIn) {
        Fahrzeug existing = fahrzeugDBAccess.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setKennzeichen(fahrzeugDtoIn.kennzeichen());
        existing.setModell(fahrzeugDtoIn.modell());
        existing.setSitze(fahrzeugDtoIn.sitze());
        existing.setAusstattung(fahrzeugDtoIn.ausstattung());

        Fahrzeug updated = fahrzeugDBAccess.update(existing);
        return ResponseEntity.ok(new FahrzeugDtoOut(updated));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FahrzeugDtoOut>> search(
            @RequestParam(name = "modell", required = false) String modell,
            @RequestParam(name = "kennzeichen", required = false) String kennzeichen,
            @RequestParam(name = "min", required = false) Integer min,
            @RequestParam(name = "max", required = false) Integer max
    ) {
        List<Fahrzeug> result = fahrzeugDBAccess.search(modell, kennzeichen, min, max);
        return ResponseEntity.ok(result.stream().map(FahrzeugDtoOut::new).toList());
    }

}
