package de.route404.ticketshop;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BuchungDBAccessTest extends IntegrationTestBase {

    @Autowired
    private BuchungDBAccess dbAccess;

    @BeforeEach
    void cleanDb() {
        dbAccess.deleteAll();
    }

    @Test
    void createBuchung_persistsAndGeneratesId() {

        Buchung b = new Buchung();
        b.setKundenId("KUNDE123");
        b.setGesamtpreis(new BigDecimal("120.50"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);

        Buchung result = dbAccess.persist(b);

        assertNotNull(result);
        assertNotNull(result.getBuchungId());
    }

    @Test
    void getById_returnsPersistedEntity() {

        Buchung b = new Buchung();
        b.setKundenId("KUNDE123");
        b.setGesamtpreis(new BigDecimal("120.50"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);

        Buchung saved = dbAccess.persist(b);

        Buchung found = dbAccess.getById(saved.getBuchungId());

        assertNotNull(found);
        assertEquals(saved.getBuchungId(), found.getBuchungId());
        assertEquals("KUNDE123", found.getKundenId());
    }

    @Test
    void getAll_returnsAllPersistedEntities() {

        Buchung b = new Buchung();
        b.setKundenId("KUNDE123");
        b.setGesamtpreis(new BigDecimal("120.50"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);

        dbAccess.persist(b);

        assertEquals(1, dbAccess.getAll().size());
    }

    @Test
    void delete_removesEntity() {

        Buchung b = new Buchung();
        b.setKundenId("KUNDE123");
        b.setGesamtpreis(new BigDecimal("120.50"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);

        Buchung saved = dbAccess.persist(b);

        boolean deleted = dbAccess.delete(saved.getBuchungId());

        assertTrue(deleted);
        assertNull(dbAccess.getById(saved.getBuchungId()));
    }
}
