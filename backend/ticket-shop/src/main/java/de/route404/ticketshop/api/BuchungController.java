package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.BuchungDtoIn;
import de.route404.ticketshop.api.dto.BuchungDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/buchungen")
public class BuchungController {

    private final BuchungDBAccess dbAccess;

    public BuchungController(BuchungDBAccess dbAccess) {
        this.dbAccess = dbAccess;
    }

    @PostMapping("/create")
    public ResponseEntity<BuchungDtoOut> create(@RequestBody BuchungDtoIn in) {

        Buchung b = new Buchung();
        b.setKundenId(in.customerId());
        b.setGesamtpreis(in.totalPrice());
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.valueOf(in.status()));

        Buchung saved = dbAccess.persist(b);
        return ResponseEntity.ok(new BuchungDtoOut(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BuchungDtoOut> getById(@PathVariable int id) {
        Buchung b = dbAccess.getById(id);
        if (b == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new BuchungDtoOut(b));
    }

    @GetMapping("/all")
    public ResponseEntity<List<BuchungDtoOut>> getAll() {
        return ResponseEntity.ok(dbAccess.getAll().stream().map(BuchungDtoOut::new).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if(dbAccess.delete(id)) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }
}

