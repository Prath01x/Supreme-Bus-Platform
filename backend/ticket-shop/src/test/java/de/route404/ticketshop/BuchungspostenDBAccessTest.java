package de.route404.ticketshop;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BuchungspostenDBAccessTest extends IntegrationTestBase {

    @Autowired
    private BuchungDBAccess buchungDB;

    @Autowired
    private BuchungspostenDBAccess postenDB;

    // ID des in Test 1 angelegten Postens für die Folge-Tests
    private static Integer gespeicherterPostenId;

    @Order(1)
    @Test
    public void createPosten() {
        Buchung b = new Buchung();
        b.setKundenId("TEST1");
        b.setGesamtpreis(new BigDecimal("10.00"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);
        buchungDB.persist(b);

        Buchungsposten p = new Buchungsposten();
        p.setBuchung(b);
        p.setFahrtId(777);
        p.setEinzelpreis(new BigDecimal("10.00"));
        p.setRabattAngewandt(new BigDecimal("0"));

        Buchungsposten result = postenDB.persist(p);

        assertNotNull(result);
        assertNotNull(result.getPostenId(), "Posten-ID muss nach persist() gesetzt sein");

        // Für die nachfolgenden Tests merken
        gespeicherterPostenId = result.getPostenId();
    }

    @Order(2)
    @Test
    public void find() {
        assertNotNull(gespeicherterPostenId, "Posten-ID aus Test 1 sollte gesetzt sein");

        Buchungsposten gefunden = postenDB.getById(gespeicherterPostenId);

        assertNotNull(gefunden, "Buchungsposten sollte gefunden werden");
        assertEquals(gespeicherterPostenId, gefunden.getPostenId());
    }

    @Order(3)
    @Test
    public void all() {
        List<Buchungsposten> alle = postenDB.getAll();

        assertNotNull(alle);
        assertFalse(alle.isEmpty(), "Liste aller Buchungsposten darf nicht leer sein");

        // Optional: prüfen, dass unser Posten in der Liste ist
        assertTrue(
                alle.stream().anyMatch(p -> gespeicherterPostenId.equals(p.getPostenId())),
                "Angelegter Posten sollte in der Gesamtliste vorkommen"
        );
    }

    @Order(4)
    @Test
    public void delete() {
        assertNotNull(gespeicherterPostenId, "Posten-ID aus Test 1 sollte gesetzt sein");

        boolean deleted = postenDB.delete(gespeicherterPostenId);
        assertTrue(deleted, "Buchungsposten sollte gelöscht werden können");

        // Sicherstellen, dass er wirklich weg ist
        assertNull(postenDB.getById(gespeicherterPostenId));
    }
}

