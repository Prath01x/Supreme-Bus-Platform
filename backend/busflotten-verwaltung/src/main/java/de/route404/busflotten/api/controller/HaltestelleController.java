package de.route404.busflotten.api.controller;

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

import de.route404.busflotten.api.dto.HaltestelleDtoIn;
import de.route404.busflotten.api.dto.HaltestelleDtoOut;
import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;

@RestController
@RequestMapping("/api/haltestellen")
public class HaltestelleController {
    
    private final HaltestelleDBAccess haltestelleDBAccess;

    public HaltestelleController(HaltestelleDBAccess haltestelleDBAccess) {
        this.haltestelleDBAccess = haltestelleDBAccess;
    }

    @PostMapping
    public ResponseEntity<HaltestelleDtoOut> create(@RequestBody HaltestelleDtoIn haltestelleDtoIn) {
        if (haltestelleDtoIn.positionDto() == null) {
            return ResponseEntity.badRequest().build();
        }
        Position position = new Position(haltestelleDtoIn.positionDto().longitude(), haltestelleDtoIn.positionDto().latitude());

        Haltestelle haltestelle = new Haltestelle();
        haltestelle.setName(haltestelleDtoIn.name());
        haltestelle.setStadt(haltestelleDtoIn.stadt());
        haltestelle.setPosition(position);

        Haltestelle saved = haltestelleDBAccess.create(haltestelle);
        return ResponseEntity.ok(new HaltestelleDtoOut(saved));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<HaltestelleDtoOut> getById(@PathVariable("id") int id) {
        Haltestelle haltestelle = haltestelleDBAccess.getById(id);
        return haltestelle == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(new HaltestelleDtoOut(haltestelle));
    }

    @GetMapping("/all")
    public ResponseEntity<List<HaltestelleDtoOut>> getAll() {
        return ResponseEntity.ok(haltestelleDBAccess.getAll().stream().map(HaltestelleDtoOut::new).toList());
    }

    @GetMapping("/search")
    public ResponseEntity<List<HaltestelleDtoOut>> search(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "stadt", required = false) String stadt,
            @RequestParam(name = "longitude", required = false) Double longitude,
            @RequestParam(name = "latitude", required = false) Double latitude
    ) {
        Position position = null;
        if (longitude != null && latitude != null) {
            position = new Position(longitude, latitude);
        }
        List<Haltestelle> result = haltestelleDBAccess.search(name, stadt, position);
        return ResponseEntity.ok(result.stream().map(HaltestelleDtoOut::new).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<HaltestelleDtoOut> update(@PathVariable("id") int id, @RequestBody HaltestelleDtoIn haltestelleDtoIn) {
        Haltestelle existing = haltestelleDBAccess.getById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setName(haltestelleDtoIn.name());
        existing.setStadt(haltestelleDtoIn.stadt());
        if (haltestelleDtoIn.positionDto() != null) {
            existing.setPosition(new Position(
                haltestelleDtoIn.positionDto().longitude(),
                haltestelleDtoIn.positionDto().latitude()
            ));
        }

        Haltestelle updated = haltestelleDBAccess.update(existing);
        return ResponseEntity.ok(new HaltestelleDtoOut(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        return haltestelleDBAccess.delete(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
