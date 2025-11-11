package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.SitzplatzreservierungDtoIn;
import de.route404.ticketshop.api.dto.SitzplatzreservierungDtoOut;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.Sitzplatzreservierung;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import de.route404.ticketshop.model.dbaccess.SitzplatzreservierungDBAccess;
import de.route404.ticketshop.model.enums.ReservierungsStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sitzplatzreservierungen")
public class SitzplatzreservierungController {

    private final SitzplatzreservierungDBAccess resDB;
    private final BuchungspostenDBAccess postenDB;

    public SitzplatzreservierungController(SitzplatzreservierungDBAccess resDB, BuchungspostenDBAccess postenDB) {
        this.resDB = resDB;
        this.postenDB = postenDB;
    }

    @PostMapping("/create")
    public ResponseEntity<SitzplatzreservierungDtoOut> create(@RequestBody SitzplatzreservierungDtoIn in) {

        Buchungsposten p = postenDB.getById(in.postenId());
        if(p == null) return ResponseEntity.badRequest().build();

        Sitzplatzreservierung r = new Sitzplatzreservierung();
        r.setBuchungsposten(p);
        r.setSitzplatznummer(in.seatNumber());
        r.setStatus(ReservierungsStatus.valueOf(in.status())); // strict

        Sitzplatzreservierung saved = resDB.persist(r);
        return ResponseEntity.ok(new SitzplatzreservierungDtoOut(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SitzplatzreservierungDtoOut> getById(@PathVariable int id) {
        Sitzplatzreservierung r = resDB.getById(id);
        if(r == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new SitzplatzreservierungDtoOut(r));
    }

    @GetMapping("/all")
    public ResponseEntity<List<SitzplatzreservierungDtoOut>> getAll() {
        return ResponseEntity.ok(resDB.getAll().stream().map(SitzplatzreservierungDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if(resDB.delete(id)) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }
}

