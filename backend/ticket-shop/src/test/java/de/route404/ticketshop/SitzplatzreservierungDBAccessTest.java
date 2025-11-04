package de.route404.ticketshop;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.Sitzplatzreservierung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import de.route404.ticketshop.model.dbaccess.SitzplatzreservierungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import de.route404.ticketshop.model.enums.ReservierungsStatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SitzplatzreservierungDBAccessTest {

    @Autowired
    private BuchungDBAccess buchungDB;
    @Autowired
    private BuchungspostenDBAccess postenDB;
    @Autowired
    private SitzplatzreservierungDBAccess reservierungDB;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3308/bestellungen_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM sitzplatzreservierung");
            stmt.executeUpdate("ALTER TABLE sitzplatzreservierung AUTO_INCREMENT = 1");
            stmt.executeUpdate("DELETE FROM buchungsposten");
            stmt.executeUpdate("ALTER TABLE buchungsposten AUTO_INCREMENT = 1");
            stmt.executeUpdate("DELETE FROM buchung");
            stmt.executeUpdate("ALTER TABLE buchung AUTO_INCREMENT = 1");
        } catch (Exception e) {throw new RuntimeException(e);}
    }

    @Order(1)
    @Test
    public void createRes() {
        Buchung b = new Buchung();
        b.setKundenId("TEST2");
        b.setGesamtpreis(new BigDecimal("99.99"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);
        buchungDB.persist(b);

        Buchungsposten p = new Buchungsposten();
        p.setBuchung(b);
        p.setFahrtId(123);
        p.setEinzelpreis(new BigDecimal("99.99"));
        p.setRabattAngewandt(new BigDecimal("0"));
        postenDB.persist(p);

        Sitzplatzreservierung r = new Sitzplatzreservierung();
        r.setBuchungsposten(p);
        r.setSitzplatznummer("A1");
        r.setStatus(ReservierungsStatus.Reserved);

        Sitzplatzreservierung result = reservierungDB.persist(r);
        assertNotNull(result);
        assertNotNull(result.getReservierungId());
    }

    @Order(2)
    @Test
    public void find() {
        assertNotNull(reservierungDB.getById(1));
    }

    @Order(3)
    @Test
    public void all() {
        assertFalse(reservierungDB.getAll().isEmpty());
    }

    @Order(4)
    @Test
    public void delete() {
        assertTrue(reservierungDB.delete(1));
    }
}

