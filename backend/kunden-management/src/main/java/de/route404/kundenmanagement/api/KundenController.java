package de.route404.kundenmanagement.api;

import de.route404.kundenmanagement.api.dto.KundeDtoIn;
import de.route404.kundenmanagement.api.dto.KundeDtoOut;
import de.route404.kundenmanagement.api.dto.LoginDtoIn;
import de.route404.kundenmanagement.model.Kunde;
import de.route404.kundenmanagement.model.KundeDBAccess;
import de.route404.kundenmanagement.security.SecurityManager;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller für Kunden-Endpoints.
 * Handles: Registrierung, Login, Logout, aktuellen User abrufen.
 *
 * Alle Endpoints außer /register und /login brauchen einen gültigen Token!
 */
@RestController
@RequestMapping("/api/kunden")
public class KundenController {

    private final KundeDBAccess kundenDBAccess;
    private final SecurityManager securityManager;

    public KundenController(KundeDBAccess dBAccess, SecurityManager securityManager) {
        this.kundenDBAccess = dBAccess;
        this.securityManager = securityManager;
    }

    /**
     * Registrierung - Neuen Kunden anlegen.
     * Passwort wird automatisch gehashed (PBKDF2 mit Salt).
     * Nach erfolgreicher Registrierung wird direkt ein Token zurückgegeben
     * (Auto-Login sozusagen).
     *
     * @param in - Kunden-Daten (username, passwort, email, etc.)
     * @return KundeDtoOut + Token im Authorization Header
     */
    @PostMapping("/register")
    public ResponseEntity<KundeDtoOut> register(@RequestBody KundeDtoIn in) {

        // Kunde in DB anlegen - Passwort-Hashing passiert in createKunde()
        Kunde kunde = kundenDBAccess.createKunde(
                in.benutzername(), in.passwort(), in.email(),
                in.vorname(), in.nachname(), in.strasse(),
                in.plz(), in.ort());

        if (kunde == null) {
            // Registrierung fehlgeschlagen (z.B. Username schon vergeben)
            return ResponseEntity.badRequest().build();
        }

        // Token erstellen für Auto-Login nach Registrierung
        // isBetreiber kann null sein, deswegen der null-check
        boolean isOperator = kunde.getIsBetreiber() != null && kunde.getIsBetreiber();
        String token = securityManager.createSession(
                kunde.getId(),
                kunde.getBenutzername(),
                isOperator
        );

        // Token im Authorization Header zurückgeben
        // Frontend kann den dann in localStorage speichern
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(new KundeDtoOut(kunde));
    }

    /**
     * Login - Token bekommen.
     * Prüft Username + Passwort und gibt bei Erfolg einen Token zurück.
     * Rate Limiting: Max 5 Versuche in 15 Minuten.
     *
     * @param loginUser - Username + Passwort
     * @return KundeDtoOut + Token im Authorization Header
     */
    @PostMapping("/login")
    public ResponseEntity<KundeDtoOut> login(@RequestBody LoginDtoIn loginUser) {

        // RATE LIMITING: Prüfen ob Login erlaubt ist
        if (!securityManager.isLoginAllowed(loginUser.benutzername())) {
            return ResponseEntity.status(429)  // 429 Too Many Requests
                    .build();
        }

        // Passwort prüfen
        Kunde kunde = kundenDBAccess.findKundeByNameAndPassword(
                loginUser.benutzername(),
                loginUser.passwort()
        );

        if (kunde == null) {
            // Login fehlgeschlagen - zähle Fehlversuch
            securityManager.registerFailedLogin(loginUser.benutzername());
            return ResponseEntity.status(401).build(); // 401 Unauthorized
        }

        // Erfolgreicher Login - setze Zähler zurück
        securityManager.registerSuccessfulLogin(loginUser.benutzername());

        // Token erstellen
        boolean isOperator = kunde.getIsBetreiber() != null && kunde.getIsBetreiber();
        String token = securityManager.createSession(
                kunde.getId(),
                kunde.getBenutzername(),
                isOperator
        );

        System.out.println("✅ Login erfolgreich: " + kunde.getBenutzername());

        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(new KundeDtoOut(kunde));
    }

    /**
     * Logout - Token ungültig machen.
     * Danach kann der Token nicht mehr verwendet werden.
     *
     * @param token - Authorization Header mit Token
     * @return 200 OK wenn erfolgreich
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        securityManager.invalidateSession(token);
        return ResponseEntity.ok().build();
    }

    /**
     * Aktuellen User abrufen (GET /api/kunden/me).
     * Praktisch um im Frontend zu prüfen ob User noch eingeloggt ist.
     *
     * @param token - Authorization Header mit Token
     * @return KundeDtoOut mit allen Userdaten
     */
    @GetMapping("/me")
    public ResponseEntity<KundeDtoOut> getCurrentUser(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        try {
            // Kunde-ID aus Token holen
            Integer kundeId = securityManager.getKundeId(token);

            // Kunde aus DB laden
            Kunde kunde = kundenDBAccess.getKundeById(kundeId);

            if (kunde == null) {
                // Sollte eigentlich nie passieren - Token ist gültig aber User nicht in DB?
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(new KundeDtoOut(kunde));

        } catch (SecurityException e) {
            // Token ungültig oder abgelaufen
            return ResponseEntity.status(401).build();
        }
    }
}