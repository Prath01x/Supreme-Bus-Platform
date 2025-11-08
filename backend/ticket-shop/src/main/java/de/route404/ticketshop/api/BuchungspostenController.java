package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.BuchungspostenDtoIn;
import de.route404.ticketshop.api.dto.BuchungspostenDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buchungsposten")
public class BuchungspostenController {

    private final BuchungspostenDBAccess postenDB;
    private final BuchungDBAccess buchungDB;

    public BuchungspostenController(BuchungspostenDBAccess postenDB, BuchungDBAccess buchungDB) {
        this.postenDB = postenDB;
        this.buchungDB = buchungDB;
    }

    @PostMapping("/create")
    public ResponseEntity<BuchungspostenDtoOut> create(@RequestBody BuchungspostenDtoIn in) {

        Buchung b = buchungDB.getById(in.bookingId());
        if(b == null) return ResponseEntity.badRequest().build();

        Buchungsposten p = new Buchungsposten();
        p.setBuchung(b);
        p.setFahrtId(in.rideId());
        p.setEinzelpreis(in.unitPrice());
        p.setRabattAngewandt(in.discountApplied());

        Buchungsposten saved = postenDB.persist(p);
        return ResponseEntity.ok(new BuchungspostenDtoOut(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BuchungspostenDtoOut> getById(@PathVariable int id) {
        Buchungsposten p = postenDB.getById(id);
        if(p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new BuchungspostenDtoOut(p));
    }

    @GetMapping("/all")
    public ResponseEntity<List<BuchungspostenDtoOut>> getAll() {
        return ResponseEntity.ok(postenDB.getAll().stream().map(BuchungspostenDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if(postenDB.delete(id)) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }
}

