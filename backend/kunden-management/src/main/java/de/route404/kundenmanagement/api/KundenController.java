package de.route404.kundenmanagement.api;

import de.route404.kundenmanagement.api.dto.KundeDtoIn;
import de.route404.kundenmanagement.api.dto.KundeDtoOut;
import de.route404.kundenmanagement.model.Kunde;
import de.route404.kundenmanagement.model.KundeDBAccess;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kunden")
public class KundenController {
    private final KundeDBAccess kundenDBAccess;
//    private final SecurityManager securityManager;

    public KundenController(KundeDBAccess dBAccess) {
        this.kundenDBAccess = dBAccess;
//        this.securityManager = securityManager;
    }

    /* ---------- REGISTRIEREN ---------- */
    @PostMapping("/register")
    public ResponseEntity<KundeDtoOut> register(@RequestBody KundeDtoIn in) {

        Kunde kunde = kundenDBAccess.createKunde(
                in.benutzername(),  in.passwort(),   in.email(),
                in.vorname(), in.nachname(),   in.strasse(),
                in.plz(), in.ort(), in.isBetreiber());

        if (kunde == null) {
            return ResponseEntity.badRequest().build();
        }

        // Token erzeugen
//        String token = securityManager.createBenutzerToken(user);

        return ResponseEntity.ok()                   // 200 OK
//                .header(HttpHeaders.AUTHORIZATION, token)
                .body(new KundeDtoOut(kunde));
    }

}
