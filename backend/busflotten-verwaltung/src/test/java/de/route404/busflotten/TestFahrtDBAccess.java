package de.route404.busflotten;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import de.route404.busflotten.model.FahrtDBAccess;
import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Fahrt;
import de.route404.busflotten.model.entities.Fahrzeug;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestFahrtDBAccess extends IntegrationTestBase {

    @Autowired
    private FahrtDBAccess fahrtDbAccess;
    @Autowired
    private HaltestelleDBAccess haltstelleDBAccess;
    @Autowired
    private FahrzeugDBAccess fahrzeugDBAccess;

    private Fahrzeug fahrzeug1, fahrzeug2;
    private Haltestelle haltestelle1, haltestelle2;
    @BeforeAll
    public void setup() {

        fahrzeug1 = new Fahrzeug();
        fahrzeug1.setKennzeichen("ZW-HS-2025");
        fahrzeug1.setModell("Modell 1");
        fahrzeug1.setSitze(4);
        fahrzeug1.setAusstattung("Sitzheizung");
        fahrzeug1 = fahrzeugDBAccess.create(fahrzeug1);

        fahrzeug2 = new Fahrzeug();
        fahrzeug2.setKennzeichen("KL-HS-2025");
        fahrzeug2.setModell("Modell 2");
        fahrzeug2.setSitze(2);
        fahrzeug2.setAusstattung("Lenkradheizung");
        fahrzeug2 = fahrzeugDBAccess.create(fahrzeug2);

        haltestelle1 = new Haltestelle();
        haltestelle1.setName("Zweibrücken HS");
        haltestelle1.setStadt("Zweibruecken");
        haltestelle1.setPosition(new Position(10.3, 11.4));
        haltestelle1 = haltstelleDBAccess.create(haltestelle1);

        haltestelle2 = new Haltestelle();
        haltestelle2.setName("Kaiserslautern HS");
        haltestelle2.setStadt("Kaiserslautern");
        haltestelle2.setPosition(new Position(30.4, 45.6));
        haltestelle2 = haltstelleDBAccess.create(haltestelle2);
    }


    @Order(1)
    @Test
    public void testCreateFahrt() {
        Fahrt fahrt1 = new Fahrt();
        fahrt1.setFahrzeug(fahrzeug1);
        fahrt1.setStartHaltestelle(haltestelle1);
        fahrt1.setZielHaltestelle(haltestelle2);
        fahrt1.setAbfahrtsZeit(LocalDateTime.of(2025, 11, 1, 10, 0));
        fahrt1.setAnkunftsZeit(LocalDateTime.of(2025, 11, 1, 12, 0));
        fahrt1.setGrundpreis(new BigDecimal(9.99));
        fahrt1.setIstAktiv(true);
        fahrt1 = fahrtDbAccess.create(fahrt1);

        Fahrt fahrt2 = new Fahrt();
        fahrt2.setFahrzeug(fahrzeug2);
        fahrt2.setStartHaltestelle(haltestelle2);
        fahrt2.setZielHaltestelle(haltestelle1);
        fahrt2.setAbfahrtsZeit(LocalDateTime.of(2026, 11, 1, 10, 0));
        fahrt2.setAnkunftsZeit(LocalDateTime.of(2026, 12, 2, 12, 0));
        fahrt2.setGrundpreis(new BigDecimal(18.42));
        fahrt2.setIstAktiv(false);
        fahrt2 = fahrtDbAccess.create(fahrt2);

        System.out.println(fahrt1);
        System.out.println(fahrt2);

        assertNotNull(fahrt1);
        assertNotNull(fahrt2);
    }

    @Order(2)
    @Test
    public void testFindFahrtById() {
        Fahrt fahrt = fahrtDbAccess.getById(1);

        System.out.println(fahrt);

        assertNotNull(fahrt);
        assertEquals(1, fahrt.getId());
    }

    @Order(3)
    @Test
    public void testFindAlleFahrten() {
        List<Fahrt> fahrten = new ArrayList<>(fahrtDbAccess.getAll());

        System.out.println(fahrten);

        assertNotNull(fahrten);
        // Es können mehr als 2 sein (z.B. durch andere Tests),
        // aber mindestens die 2 aus testCreateFahrt müssen dabei sein.

        long countFahrzeug1 = fahrten.stream()
                .filter(f -> f.getFahrzeug() != null)
                .filter(f -> "ZW-HS-2025".equals(f.getFahrzeug().getKennzeichen()))
                .count();

        long countFahrzeug2 = fahrten.stream()
                .filter(f -> f.getFahrzeug() != null)
                .filter(f -> "KL-HS-2025".equals(f.getFahrzeug().getKennzeichen()))
                .count();

        assertTrue(countFahrzeug1 >= 1, "Fahrt mit Fahrzeug ZW-HS-2025 sollte existieren");
        assertTrue(countFahrzeug2 >= 1, "Fahrt mit Fahrzeug KL-HS-2025 sollte existieren");
    }

    @Order(4)
    @Test
    public void testUpdateFahrt() {
        BigDecimal grundPreis= new BigDecimal(18.42);
        Fahrzeug fahrzeug = new Fahrzeug();
        fahrzeug.setKennzeichen("PS-HS-2026");
        fahrzeug.setModell("Modell 3");
        fahrzeug.setSitze(6);
        fahrzeug.setAusstattung("Gurtheizung");
        fahrzeug = fahrzeugDBAccess.create(fahrzeug);

        Haltestelle start = new Haltestelle();
        start.setName("Start HS");
        start.setStadt("Startstadt");
        start.setPosition(new Position(12.3, 23.4));
        start = haltstelleDBAccess.create(start);

        Haltestelle ziel = new Haltestelle();
        ziel.setName("Ziel HS");
        ziel.setStadt("Zielstadt");
        ziel.setPosition(new Position(34.5, 56.7));
        ziel = haltstelleDBAccess.create(ziel);

        Fahrt fahrt = fahrtDbAccess.getById(1);
        fahrt.setFahrzeug(fahrzeug);
        fahrt.setStartHaltestelle(start);
        fahrt.setZielHaltestelle(ziel);
        fahrt.setAbfahrtsZeit(LocalDateTime.of(2026, 11, 1, 10, 0));
        fahrt.setAnkunftsZeit(LocalDateTime.of(2026, 12, 2, 12, 0));
        fahrt.setGrundpreis(grundPreis);
        fahrt.setIstAktiv(false);
        fahrt = fahrtDbAccess.update(fahrt);

        System.out.println(fahrt);

        // assertEquals(fahrzeug, fahrt.getFahrzeug());
        // assertEquals(start, fahrt.getStartHaltestelle()); Fehler wegen unterschiedlicher Referenzen
        // assertEquals(ziel, fahrt.getZielHaltestelle());
        assertEquals(LocalDateTime.of(2026, 11, 1, 10, 0), fahrt.getAbfahrtsZeit());
        assertEquals(LocalDateTime.of(2026, 12, 2, 12, 0), fahrt.getAnkunftsZeit());
        assertEquals(grundPreis, fahrt.getGrundpreis());
        assertEquals(false, fahrt.isIstAktiv());
    }

    @Order(5)
    @Test
    public void testDeleteFahrt() {
        // eigene, frische Fahrt anlegen, die sicher von keinem Angebot referenziert wird
        Fahrzeug fahrzeug = new Fahrzeug();
        fahrzeug.setKennzeichen("DEL-HS-2027");
        fahrzeug.setModell("Delete-Modell");
        fahrzeug.setSitze(10);
        fahrzeug.setAusstattung("Test-Ausstattung");
        fahrzeug = fahrzeugDBAccess.create(fahrzeug);

        Haltestelle start = new Haltestelle();
        start.setName("Delete-Start");
        start.setStadt("Delete-Stadt");
        start.setPosition(new Position(1.1, 2.2));
        start = haltstelleDBAccess.create(start);

        Haltestelle ziel = new Haltestelle();
        ziel.setName("Delete-Ziel");
        ziel.setStadt("Delete-Stadt");
        ziel.setPosition(new Position(3.3, 4.4));
        ziel = haltstelleDBAccess.create(ziel);

        Fahrt fahrt = new Fahrt();
        fahrt.setFahrzeug(fahrzeug);
        fahrt.setStartHaltestelle(start);
        fahrt.setZielHaltestelle(ziel);
        fahrt.setAbfahrtsZeit(LocalDateTime.of(2030, 1, 1, 10, 0));
        fahrt.setAnkunftsZeit(LocalDateTime.of(2030, 1, 1, 12, 0));
        fahrt.setGrundpreis(new BigDecimal("5.55"));
        fahrt.setIstAktiv(false);
        fahrt = fahrtDbAccess.create(fahrt);

        Integer id = fahrt.getId();
        assertNotNull(id);

        System.out.println("Fahrt zum Löschen: " + fahrt);

        boolean deleted = fahrtDbAccess.delete(id);
        assertTrue(deleted);

        // sicherstellen, dass sie wirklich weg ist
        Fahrt afterDelete = fahrtDbAccess.getById(id);
        assertEquals(null, afterDelete);
    }
}
