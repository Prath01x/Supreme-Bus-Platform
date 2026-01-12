package de.route404.ticketshop.api;

import de.route404.ticketshop.api.dto.BuchungDtoIn;
import de.route404.ticketshop.api.dto.BuchungDtoOut;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.service.BuchungService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buchungen")
public class BuchungController {

    private final BuchungDBAccess dbAccess;
    private final BuchungService buchungService;

    public BuchungController(BuchungDBAccess dbAccess, BuchungService buchungService) {
        this.dbAccess = dbAccess;
        this.buchungService = buchungService;
    }

    @PostMapping("/create")
    public ResponseEntity<BuchungDtoOut> create(@RequestBody BuchungDtoIn in) {
        Buchung saved = buchungService.createBooking(
                in.customerId(),
                in.angebotId()
        );
        return ResponseEntity.ok(new BuchungDtoOut(saved));
    }

    @PutMapping("/stornieren/{id}")
    public ResponseEntity<BuchungDtoOut> storniereBuchung(@PathVariable Integer id) {
        try {
            Buchung stornierteBuchung = buchungService.storniereBuchung(id);
            return ResponseEntity.ok(new BuchungDtoOut(stornierteBuchung));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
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

    @GetMapping("/customer/{kundenId}")
    public ResponseEntity<List<BuchungDtoOut>> getAllByCustomer(@PathVariable String kundenId) {
        var list = dbAccess.getAllByKundenId(kundenId)
                .stream()
                .map(BuchungDtoOut::new)
                .toList();

        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if(dbAccess.delete(id)) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }
}
