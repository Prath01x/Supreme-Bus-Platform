package de.route404.busflotten;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.HaltstelleDBAccess;
import de.route404.busflotten.model.entities.Fahrt;
import de.route404.busflotten.model.entities.Fahrzeug;
import de.route404.busflotten.model.entities.Haltestelle;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestFahrtDBAccess {

    @Autowired
    private FahrtDBAccess fahrtDbAccess;
    @Autowired
    private HaltstelleDBAccess haltstelleDBAccess;
    @Autowired
    private FahrzeugDBAccess fahrzeugDBAccess;

    private Fahrzeug fahrzeug1, fahrzeug2;
    private Haltestelle startHaltestelle1, zielHaltestelle1, startHaltestelle2, zielHaltestelle2;

    @BeforeAll
    public void setup() {
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3309/fahrzeuge_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM fahrt");
            stmt.executeUpdate("ALTER TABLE fahrt AUTO_INCREMENT = 1");
        
            stmt.executeUpdate("DELETE FROM fahrzeug");
            stmt.executeUpdate("ALTER TABLE fahrzeug AUTO_INCREMENT = 1");
        
            stmt.executeUpdate("DELETE FROM haltestelle");
            stmt.executeUpdate("ALTER TABLE haltestelle AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    
        fahrzeug1 = fahrzeugDBAccess.createFahrzeug("ZW-HS-2025", "Modell 1", 4, "Sitzheizung");
        fahrzeug2 = fahrzeugDBAccess.createFahrzeug("KL-HS-2025", "Modell 2", 2, "Lenkradheizung");
    
        startHaltestelle1 = haltstelleDBAccess.createHaltestelle("Zweibrücken HS", "Zweibruecken", BigDecimal.valueOf(10.3), BigDecimal.valueOf(11.4));
        zielHaltestelle1 = haltstelleDBAccess.createHaltestelle("Kaiserslautern HS", "Kaiserslautern", BigDecimal.valueOf(30.4), BigDecimal.valueOf(45.6));
    
        startHaltestelle2 = haltstelleDBAccess.createHaltestelle("Kaiserslautern HS", "Kaiserslautern", BigDecimal.valueOf(30.4), BigDecimal.valueOf(45.6));
        zielHaltestelle2 = haltstelleDBAccess.createHaltestelle("Zweibrücken HS", "Zweibruecken", BigDecimal.valueOf(10.3), BigDecimal.valueOf(11.4));
    }


    @Order(1)
    @Test
    public void testCreateFahrt() {
        Fahrt fahrt1 = fahrtDbAccess.createFahrt(fahrzeug1, startHaltestelle1, zielHaltestelle1,
                LocalDateTime.of(2025, 11, 1, 10, 0),
                LocalDateTime.of(2025, 11, 1, 12, 0),
                new BigDecimal("9.99"), true);

        Fahrt fahrt2 = fahrtDbAccess.createFahrt(fahrzeug2, startHaltestelle2, zielHaltestelle2,
                LocalDateTime.of(2026, 11, 1, 10, 0),
                LocalDateTime.of(2026, 12, 2, 12, 0),
                new BigDecimal("18.42"), false);

        System.out.println(fahrt1);
        System.out.println(fahrt2);

        assertNotNull(fahrt1);
        assertNotNull(fahrt2);
    }

    @Order(2)
    @Test
    public void testFindFahrtById() {
        Fahrt fahrt = fahrtDbAccess.getFahrtById(1);

        System.out.println(fahrt);

        assertNotNull(fahrt);
        assertEquals(1, fahrt.getId());
    }

    @Order(3)
    @Test
    public void testFindAlleFahrten() {
        List<Fahrt> fahrten = new ArrayList<>(fahrtDbAccess.getAlleFahrten());

        System.out.println(fahrten);

        assertNotNull(fahrten);
        assertEquals(2, fahrten.size());
    }

    @Order(4)
    @Test
    public void testUpdateFahrt() {
        // Persistierte Entities für Update verwenden
        Fahrzeug neuesFahrzeug = fahrzeugDBAccess.createFahrzeug("PS-HS-2026", "Modell3", 6, "Gurtheizung");
        Haltestelle neuerStart = haltstelleDBAccess.createHaltestelle("Start HS", "Startstadt", BigDecimal.valueOf(12.3), BigDecimal.valueOf(23.4));
        Haltestelle neuesZiel = haltstelleDBAccess.createHaltestelle("Ziel HS", "Zielstadt", BigDecimal.valueOf(34.5), BigDecimal.valueOf(56.7));

        Fahrt fahrt = fahrtDbAccess.updateFahrt(1, neuesFahrzeug, neuerStart, neuesZiel,
                LocalDateTime.of(2026, 11, 1, 10, 0),
                LocalDateTime.of(2026, 12, 2, 12, 0),
                new BigDecimal("18.42"), false);

        System.out.println(fahrt);

        assertEquals(LocalDateTime.of(2026, 11, 1, 10, 0), fahrt.getAbfahrtsZeit());
        assertEquals(LocalDateTime.of(2026, 12, 2, 12, 0), fahrt.getAnkunftsZeit());
        assertEquals(new BigDecimal("18.42"), fahrt.getGrundpreis());
        assertEquals(false, fahrt.isIstAktiv());
    }

    @Order(5)
    @Test
    public void testDeleteFahrt() {
        Fahrt fahrt = fahrtDbAccess.getFahrtById(1);

        System.out.println(fahrt);

        assertNotNull(fahrt);
        assertEquals(1, fahrt.getId());

        boolean deleted = fahrtDbAccess.deleteFahrt(1);
        assertTrue(deleted);
    }
}
