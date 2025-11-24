package de.route404.busflotten;

import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.entities.Fahrzeug;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestFahrzeugDBAccess extends IntegrationTestBase {

    @Autowired
    private FahrzeugDBAccess fahrzeugDBAccess;

    @Order(1)
    @Test
    public void testCreateFahrzeug()
    {
        Fahrzeug fahrzeug1 = new Fahrzeug();
        fahrzeug1.setKennzeichen("ZW-HS-2025");
        fahrzeug1.setModell("Modell 1");
        fahrzeug1.setSitze(4);
        fahrzeug1.setAusstattung("Sitzheizung");
        fahrzeug1 = fahrzeugDBAccess.create(fahrzeug1);

        Fahrzeug fahrzeug2 = new Fahrzeug();
        fahrzeug2.setKennzeichen("KL-HS-2025");
        fahrzeug2.setModell("Modell 2");
        fahrzeug2.setSitze(2);
        fahrzeug2.setAusstattung("Lenkradheizung");
        fahrzeug2 = fahrzeugDBAccess.create(fahrzeug2);

        System.out.println(fahrzeug1);
        System.out.println(fahrzeug2);

        assertNotNull(fahrzeug1);
        assertNotNull(fahrzeug2);
    }

    @Order(2)
    @Test
    public void testFindFahrzeugById()
    {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(1);

        System.out.println(fahrzeug);

        assertEquals(1, fahrzeug.getId());
        assertNotNull(fahrzeug);
    }

    @Order(3)
    @Test
    public void testFindAlleFahrzeuge()
    {
        List<Fahrzeug> fahrzeuge = new ArrayList<>(fahrzeugDBAccess.getAll());

        System.out.println(fahrzeuge);

        assertNotNull(fahrzeuge);

        // Prüfen, dass mindestens ein Fahrzeug mit den Kennzeichen aus testCreateFahrzeug existiert
        boolean hatErstes = fahrzeuge.stream()
                .anyMatch(f -> "ZW-HS-2025".equals(f.getKennzeichen()));

        boolean hatZweites = fahrzeuge.stream()
                .anyMatch(f -> "KL-HS-2025".equals(f.getKennzeichen()));

        assertTrue(hatErstes, "Es sollte ein Fahrzeug mit Kennzeichen ZW-HS-2025 geben");
        assertTrue(hatZweites, "Es sollte ein Fahrzeug mit Kennzeichen KL-HS-2025 geben");
    }

    @Order(4)
    @Test
    public void testUpdateFahrzeug()
    {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(1);
        fahrzeug.setKennzeichen("PS-HS-2026");
        fahrzeug.setModell("Modell3");
        fahrzeug.setSitze(6);
        fahrzeug.setAusstattung("Gurtheizung");
        fahrzeug = fahrzeugDBAccess.update(fahrzeug);

        System.out.println(fahrzeug);

        assertEquals("PS-HS-2026", fahrzeug.getKennzeichen());
        assertEquals("Modell3", fahrzeug.getModell());
        assertEquals(6, fahrzeug.getSitze());
        assertEquals("Gurtheizung", fahrzeug.getAusstattung());
    }

    @Order(5)
    @Test
    public void testDeleteFahrzeug()
    {
        Fahrzeug fahrzeug = fahrzeugDBAccess.getById(1);

        System.out.println(fahrzeug);

        assertEquals(1, fahrzeug.getId());
        assertNotNull(fahrzeug);

        boolean deleted = fahrzeugDBAccess.delete(1);

        assertTrue(deleted);
    }
}
