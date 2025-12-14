package de.route404.kundenmanagement.api;

import de.route404.kundenmanagement.api.dto.KundeDtoOut;
import de.route404.kundenmanagement.api.dto.LoginDtoIn;
import de.route404.kundenmanagement.model.Kunde;
import de.route404.kundenmanagement.model.KundeDBAccess;
import de.route404.kundenmanagement.security.SecurityManager;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller für Operator-Login.
 * Unterschied zu normalem Login: prüft auch ob isBetreiber = true ist.
 * Nur Operatoren dürfen sich hier einloggen.
 */
@RestController
@RequestMapping("/api/operator")
public class OperatorController {

    private final KundeDBAccess kundenDBAccess;
    private final SecurityManager securityManager;

    public OperatorController(KundeDBAccess dBAccess, SecurityManager securityManager) {
        this.kundenDBAccess = dBAccess;
        this.securityManager = securityManager;
    }

    /**
     * Operator Login - nur für User mit isBetreiber = true.
     * Normale Kunden können sich hier NICHT einloggen.
     *
     * @param loginUser - Username + Passwort
     * @return KundeDtoOut + Token im Authorization Header
     */
    @PostMapping("/login")
    public ResponseEntity<KundeDtoOut> operatorLogin(@RequestBody LoginDtoIn loginUser) {

        // Spezielle Methode die auch isBetreiber prüft
        Kunde kunde = kundenDBAccess.findKundeByNameAndPasswordAndOperator(
                loginUser.benutzername(),
                loginUser.passwort()
        );

        if (kunde == null) {
            // Login fehlgeschlagen - entweder falsches Passwort oder kein Operator
            System.out.println("❌ Operator-Login fehlgeschlagen für: " + loginUser.benutzername());
            return ResponseEntity.status(401).build(); // 401 Unauthorized
        }

        // Token erstellen mit isOperator = true
        String token = securityManager.createSession(
                kunde.getId(),
                kunde.getBenutzername(),
                true  // isOperator wird explizit auf true gesetzt
        );

        System.out.println("✅ Operator-Login erfolgreich: " + kunde.getBenutzername());

        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(new KundeDtoOut(kunde));
    }

    /**
     * Operator Logout.
     * Gleich wie normaler Logout, macht keinen Unterschied.
     *
     * @param token - Authorization Header mit Token
     * @return 200 OK
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String token) {
        securityManager.invalidateSession(token);
        System.out.println("🚪 Operator-Logout");
        return ResponseEntity.ok().build();
    }
}