package de.route404.busflotten;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import de.route404.busflotten.model.AngebotDBAccess;
import de.route404.busflotten.model.entities.Angebot;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestAngebotDBAccess {

    @Autowired
    private AngebotDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3309/fahrzeuge_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM angebot");
            stmt.executeUpdate("ALTER TABLE angebot AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Order(1)
    @Test
    public void testCreateAngebot()
    {
        Angebot angebot1 = dbAccess.createAngebot("Angebot1", "Beschreibung1", new BigDecimal("9.99"), LocalDate.of(2025, 11, 1), true);
        Angebot angebot2 = dbAccess.createAngebot("Angebot2", "Beschreibung2", new BigDecimal("18.42"), LocalDate.of(2026, 12, 2), false);

        System.out.println(angebot1);
        System.out.println(angebot2);

        assertNotNull(angebot1);
        assertNotNull(angebot2);
    }

    @Order(2)
    @Test
    public void testFindAngebotById()
    {
        Angebot angebot = dbAccess.getAngebotById(1);

        System.out.println(angebot);

        assertEquals(1, angebot.getId());
        assertNotNull(angebot);
    }

    @Order(3)
    @Test
    public void testFindAlleAngebote()
    {
        List<Angebot> angebote = new ArrayList<>(dbAccess.getAlleAngebote());

        System.out.println(angebote);

        assertNotNull(angebote);
        assertEquals(2, angebote.size());
    }

    @Order(4)
    @Test
    public void testUpdateAngebot()
    {
        Angebot angebot = dbAccess.updateAngebot(1, "Angebot2", "Beschreibung2", new BigDecimal("18.42"), LocalDate.of(2026, 12, 2), false);

        System.out.println(angebot);

        assertEquals("Angebot2", angebot.getName());
        assertEquals("Beschreibung2", angebot.getBeschreibung());
        assertEquals(new BigDecimal("18.42"), angebot.getRabattProzent());
        assertEquals(LocalDate.of(2026, 12, 2), angebot.getGueltigBis());
        assertEquals(false, angebot.isIstLastMinute());
    }

    @Order(5)
    @Test
    public void testDeleteAngebot()
    {
        Angebot angebot = dbAccess.getAngebotById(1);

        System.out.println(angebot);

        assertEquals(1, angebot.getId());
        assertNotNull(angebot);

        boolean deleted = dbAccess.deleteAngebot(1);

        assertTrue(deleted);
    }
}
