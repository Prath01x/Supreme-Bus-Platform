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

@RestController
@RequestMapping("/api/angebote")
public class AngebotController {

    private final AngebotDBAccess angebotDBAccess;

    public AngebotController(AngebotDBAccess angebotDBAccess) {
        this.angebotDBAccess = angebotDBAccess;
    }

    @PostMapping("/create")
    public ResponseEntity<AngebotDtoOut> create(@RequestBody AngebotDtoIn angebotDtoIn) {
        Angebot angebot = new Angebot();
        angebot.setName(angebotDtoIn.name());
        angebot.setBeschreibung(angebotDtoIn.beschreibung());
        angebot.setRabattProzent(angebotDtoIn.rabattProzent());
        angebot.setGueltigBis(angebotDtoIn.gueltigBis());
        angebot.setIstLastMinute(angebotDtoIn.istLastMinute());

        Angebot saved = angebotDBAccess.create(angebot);
        return ResponseEntity.ok(new AngebotDtoOut(saved));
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
