package de.route404.ticketshop;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.Buchungsposten;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.dbaccess.BuchungspostenDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BuchungspostenDBAccessTest {

    @Autowired
    private BuchungDBAccess buchungDB;

    @Autowired
    private BuchungspostenDBAccess postenDB;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3308/bestellungen_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM buchungsposten");
            stmt.executeUpdate("ALTER TABLE buchungsposten AUTO_INCREMENT = 1");
            stmt.executeUpdate("DELETE FROM buchung");
            stmt.executeUpdate("ALTER TABLE buchung AUTO_INCREMENT = 1");
        } catch (Exception e) {throw new RuntimeException(e);}
    }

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
        assertNotNull(result.getPostenId());
    }

    @Order(2)
    @Test
    public void find() {
        assertNotNull(postenDB.getById(1));
    }

    @Order(3)
    @Test
    public void all() {
        assertFalse(postenDB.getAll().isEmpty());
    }

    @Order(4)
    @Test
    public void delete() {
        assertTrue(postenDB.delete(1));
    }
}
