package de.route404.ticketshop;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.dbaccess.BuchungDBAccess;
import de.route404.ticketshop.model.enums.Buchungsstatus;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class BuchungDBAccessTest {

    @Autowired
    private BuchungDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3308/bestellungen_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM buchung");
            stmt.executeUpdate("ALTER TABLE buchung AUTO_INCREMENT = 1");
        } catch (Exception e) {throw new RuntimeException(e);}
    }

    @Order(1)
    @Test
    public void createBuchung() {
        Buchung b = new Buchung();
        b.setKundenId("KUNDE123");
        b.setGesamtpreis(new BigDecimal("120.50"));
        b.setBuchungsdatum(Instant.now());
        b.setBuchungsstatus(Buchungsstatus.Confirmed);

        Buchung result = dbAccess.persist(b);
        assertNotNull(result);
        assertNotNull(result.getBuchungId());
    }

    @Order(2)
    @Test
    public void testFindBuchungById() {
        Buchung b = dbAccess.getById(1);
        assertNotNull(b);
        assertEquals(1, b.getBuchungId());
    }

    @Order(3)
    @Test
    public void testFindAllBuchungen() {
        assertFalse(dbAccess.getAll().isEmpty());
    }

    @Order(4)
    @Test
    public void testDeleteBuchung() {
        assertTrue(dbAccess.delete(1));
    }
}

