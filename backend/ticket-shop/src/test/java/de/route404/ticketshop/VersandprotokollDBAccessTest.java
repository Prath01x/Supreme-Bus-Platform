package de.route404.ticketshop;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Versandprotokoll;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.VersandprotokollDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VersandprotokollDBAccessTest extends IntegrationTestBase{

    @Autowired
    private BuchungDBAccess buchungDB;

    @Autowired
    private VersandprotokollDBAccess versandDB;


    @Order(1)
    @Test
    public void createVersand() {
        Buchung b = new Buchung();
        b.setKundenId("TEST3");
        b.setGesamtpreis(new BigDecimal("10.00"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);
        buchungDB.persist(b);

        Versandprotokoll v = new Versandprotokoll();
        v.setBuchung(b);
        v.setTicketnummer("T123456789");
        v.setVersandDatumZeit(Instant.now());
        v.setVersandAdresse("Testadresse 1");

        Versandprotokoll r = versandDB.persist(v);
        assertNotNull(r);
        assertNotNull(r.getLogId());
    }

    @Order(2)
    @Test
    public void find() {
        assertNotNull(versandDB.getById(1));
    }

    @Order(3)
    @Test
    public void all() {
        assertFalse(versandDB.getAll().isEmpty());
    }

    @Order(4)
    @Test
    public void delete() {
        assertTrue(versandDB.delete(1));
    }
}

