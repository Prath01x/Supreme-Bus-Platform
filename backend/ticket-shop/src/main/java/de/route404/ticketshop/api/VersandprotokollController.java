package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.VersandprotokollDtoIn;
import de.route404.ticketshop.api.dto.VersandprotokollDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Versandprotokoll;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.VersandprotokollDBAccess;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/versandprotokoll")
public class VersandprotokollController {

    private final VersandprotokollDBAccess dbAccess;
    private final BuchungDBAccess buchungDB;

    public VersandprotokollController(VersandprotokollDBAccess dbAccess, BuchungDBAccess buchungDB) {
        this.dbAccess = dbAccess;
        this.buchungDB = buchungDB;
    }

    @PostMapping("/create")
    public ResponseEntity<VersandprotokollDtoOut> create(@RequestBody VersandprotokollDtoIn in) {

        Buchung b = buchungDB.getById(in.bookingId());
        if(b == null) return ResponseEntity.badRequest().build();

        Versandprotokoll v = new Versandprotokoll();
        v.setBuchung(b);
        v.setTicketnummer(in.ticketNumber());
        v.setVersandDatumZeit(Instant.now());
        v.setVersandAdresse(in.shippedAddress());

        Versandprotokoll saved = dbAccess.persist(v);
        return ResponseEntity.ok(new VersandprotokollDtoOut(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VersandprotokollDtoOut> getById(@PathVariable int id) {
        Versandprotokoll v = dbAccess.getById(id);
        if(v == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new VersandprotokollDtoOut(v));
    }

    @GetMapping("/all")
    public ResponseEntity<List<VersandprotokollDtoOut>> getAll() {
        return ResponseEntity.ok(dbAccess.getAll().stream().map(VersandprotokollDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if(dbAccess.delete(id)) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }
}

