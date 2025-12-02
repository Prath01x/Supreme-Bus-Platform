package de.route404.busflotten;

import de.route404.busflotten.model.AngebotDBAccess;
import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Angebot;
import de.route404.busflotten.model.entities.Fahrzeug;
import de.route404.busflotten.model.entities.Fahrt;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestAngebotDBAccess extends IntegrationTestBase {

    @Autowired
    private AngebotDBAccess angebotDBAccess;

    @Autowired
    private FahrtDBAccess fahrtDBAccess;

    @Autowired
    private FahrzeugDBAccess fahrzeugDBAccess;

    @Autowired
    private HaltestelleDBAccess haltestelleDBAccess;

    /**
     * Erzeugt eine gültige Fahrt mit Fahrzeug + Start-/Ziel-Haltestelle,
     * so dass alle not-null Constraints erfüllt sind.
     */
    private Fahrt createTestFahrt() {
        // Fahrzeug
        Fahrzeug fahrzeug = new Fahrzeug();
        fahrzeug.setKennzeichen("TEST-123");
        fahrzeug.setModell("Testbus");
        fahrzeug.setSitze(50);
        fahrzeug.setAusstattung("Klimaanlage, WLAN");
        fahrzeug = fahrzeugDBAccess.create(fahrzeug);

        // Start-Haltestelle
        Haltestelle start = new Haltestelle();
        start.setName("Start-Haltestelle");
        start.setStadt("Startstadt");
        // Position: hier Beispielwerte – ggf. Position-Konstruktor anpassen
        start.setPosition(new Position(52.5200, 13.4050)); // Berlin z.B.
        start = haltestelleDBAccess.create(start);

        // Ziel-Haltestelle
        Haltestelle ziel = new Haltestelle();
        ziel.setName("Ziel-Haltestelle");
        ziel.setStadt("Zielstadt");
        ziel.setPosition(new Position(48.1371, 11.5754)); // München z.B.
        ziel = haltestelleDBAccess.create(ziel);

        // Fahrt
        Fahrt fahrt = new Fahrt();
        fahrt.setFahrzeug(fahrzeug);
        fahrt.setStartHaltestelle(start);
        fahrt.setZielHaltestelle(ziel);
        fahrt.setAbfahrtsZeit(LocalDateTime.now().plusDays(1));
        fahrt.setAnkunftsZeit(LocalDateTime.now().plusDays(1).plusHours(4));
        fahrt.setGrundpreis(new BigDecimal("29.99"));
        fahrt.setIstAktiv(true);

        return fahrtDBAccess.create(fahrt);
    }

    @Order(1)
    @Test
    public void testCreateAngebot() {
        Fahrt fahrt = createTestFahrt();

        Angebot angebot1 = new Angebot();
        angebot1.setName("Angebot1");
        angebot1.setBeschreibung("Beschreibung1");
        angebot1.setRabattProzent(new BigDecimal("9.99"));
        angebot1.setGueltigBis(LocalDate.of(2025, 11, 1));
        angebot1.setIstLastMinute(true);
        angebot1.setFahrt(fahrt);   // 🔴 WICHTIG
        angebot1 = angebotDBAccess.create(angebot1);

        Angebot angebot2 = new Angebot();
        angebot2.setName("Angebot2");
        angebot2.setBeschreibung("Beschreibung2");
        angebot2.setRabattProzent(new BigDecimal("18.42"));
        angebot2.setGueltigBis(LocalDate.of(2026, 12, 2));
        angebot2.setIstLastMinute(false);
        angebot2.setFahrt(fahrt);   // 🔴 WICHTIG
        angebot2 = angebotDBAccess.create(angebot2);

        System.out.println(angebot1);
        System.out.println(angebot2);

        assertNotNull(angebot1.getId());
        assertNotNull(angebot2.getId());
        assertNotNull(angebot1.getFahrt());
        assertNotNull(angebot2.getFahrt());
    }

    @Order(2)
    @Test
    public void testFindAngebotById() {
        Angebot angebot = angebotDBAccess.getById(1);

        System.out.println(angebot);

        assertNotNull(angebot);
        assertEquals(1, angebot.getId());
        assertNotNull(angebot.getFahrt());
    }

    @Order(3)
    @Test
    public void testFindAlleAngebote() {
        List<Angebot> angebote = new ArrayList<>(angebotDBAccess.getAll());

        System.out.println(angebote);

        assertNotNull(angebote);
        assertEquals(2, angebote.size());
    }

    @Order(4)
    @Test
    public void testUpdateAngebot() {
        Angebot angebot = angebotDBAccess.getById(2);
        assertNotNull(angebot);

        angebot.setBeschreibung("Beschreibung2_neu");
        angebot.setIstLastMinute(false);

        Angebot updated = angebotDBAccess.update(angebot);

        System.out.println(updated);

        assertEquals(2, updated.getId());
        assertEquals("Angebot2", updated.getName());
        assertEquals("Beschreibung2_neu", updated.getBeschreibung());
        assertFalse(updated.getIstLastMinute());
        assertNotNull(updated.getFahrt());
    }

    @Order(5)
    @Test
    public void testDeleteAngebot() {
        Angebot angebot = angebotDBAccess.getById(1);

        System.out.println(angebot);

        assertNotNull(angebot);
        assertEquals(1, angebot.getId());

        boolean deleted = angebotDBAccess.delete(1);

        assertTrue(deleted);
        assertNull(angebotDBAccess.getById(1));
    }
}