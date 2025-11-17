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
    private AngebotDBAccess angebotDBAccess;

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
        Angebot angebot1 = new Angebot();
        angebot1.setName("Angebot1");
        angebot1.setBeschreibung("Beschreibung1");
        angebot1.setRabattProzent(new BigDecimal("9.99"));
        angebot1.setGueltigBis(LocalDate.of(2025, 11, 1));
        angebot1.setIstLastMinute(true);
        angebot1 = angebotDBAccess.create(angebot1);

        Angebot angebot2 = new Angebot();
        angebot2.setName("Angebot2");
        angebot2.setBeschreibung("Beschreibung2");
        angebot2.setRabattProzent(new BigDecimal("18.42"));
        angebot2.setGueltigBis(LocalDate.of(2026, 12, 2));
        angebot2.setIstLastMinute(false);
        angebot2 = angebotDBAccess.create(angebot2);

        System.out.println(angebot1);
        System.out.println(angebot2);

        assertNotNull(angebot1);
        assertNotNull(angebot2);
    }

    @Order(2)
    @Test
    public void testFindAngebotById()
    {
        Angebot angebot = angebotDBAccess.getById(1);

        System.out.println(angebot);

        assertEquals(1, angebot.getId());
        assertNotNull(angebot);
    }

    @Order(3)
    @Test
    public void testFindAlleAngebote()
    {
        List<Angebot> angebote = new ArrayList<>(angebotDBAccess.getAll());

        System.out.println(angebote);

        assertNotNull(angebote);
        assertEquals(2, angebote.size());
    }

    @Order(4)
    @Test
    public void testUpdateAngebot()
    {
        Angebot angebot = new Angebot();
        angebot.setName("Angebot2");
        angebot.setBeschreibung("Beschreibung2");
        angebot.setRabattProzent(new BigDecimal("18.42"));
        angebot.setGueltigBis(LocalDate.of(2026, 12, 2));
        angebot.setIstLastMinute(false);
        angebot = angebotDBAccess.update(angebot);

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
        Angebot angebot = angebotDBAccess.getById(1);

        System.out.println(angebot);

        assertEquals(1, angebot.getId());
        assertNotNull(angebot);

        boolean deleted = angebotDBAccess.delete(1);

        assertTrue(deleted);
    }
}
