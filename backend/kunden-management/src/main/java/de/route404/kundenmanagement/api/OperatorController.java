package de.route404.kundenmanagement.api;

import de.route404.kundenmanagement.api.dto.KundeDtoOut;
import de.route404.kundenmanagement.api.dto.LoginDtoIn;
import de.route404.kundenmanagement.model.Kunde;
import de.route404.kundenmanagement.model.KundeDBAccess;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operator")
public class OperatorController {

    private final KundeDBAccess kundenDBAccess;
//    private final SecurityManager securityManager;

    public OperatorController(KundeDBAccess dBAccess) {
        this.kundenDBAccess = dBAccess;
//        this.securityManager = securityManager;
    }

    /* ---------- Operator Login ---------- */
    @PostMapping("/login")
    public ResponseEntity<KundeDtoOut> operatorlogin(@RequestBody LoginDtoIn loginUser) {
        //System.out.println(loginUser.toString());
        Kunde kunde = kundenDBAccess.findKundeByNameAndPasswordAndOperator(loginUser.benutzername(), loginUser.passwort());

        if (kunde == null) {
            return ResponseEntity.notFound().build();
        }

        //String token = securityManager.createBenutzerToken(user);
        KundeDtoOut kundeDtoOut = new KundeDtoOut(kunde);
        return ResponseEntity.ok()
                //.header("Authorization", token )
                .body(kundeDtoOut);
    }
}