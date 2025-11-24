package de.route404.busflotten;


import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestHaltestelleDBAccess extends IntegrationTestBase {

    @Autowired
    private HaltestelleDBAccess haltstelleDBAccess;

    @Order(1)
    @Test
    public void testCreateHaltstelle()
    {
        Haltestelle haltestelle1 = new Haltestelle();
        haltestelle1.setName("Zweibrücken HS");
        haltestelle1.setStadt("Zweibruecken");
        haltestelle1.setPosition(new Position(10.3, 11.4));
        haltestelle1 = haltstelleDBAccess.create(haltestelle1);

        Haltestelle haltestelle2 = new Haltestelle();
        haltestelle2.setName("Kaiserslautern HS");
        haltestelle2.setStadt("Kaiserslautern");
        haltestelle2.setPosition(new Position(30.4, 45.6));
        haltestelle2 = haltstelleDBAccess.create(haltestelle2);

        System.out.println(haltestelle1);
        System.out.println(haltestelle2);

        assertNotNull(haltestelle1);
        assertNotNull(haltestelle2);
    }
    
    @Order(2)
    @Test
    public void testFindHaltestelleById()
    {
        Haltestelle haltestelle = haltstelleDBAccess.getById(1);

        System.out.println(haltestelle);
        
        assertEquals(1, haltestelle.getId());
        assertNotNull(haltestelle);
    }

    @Order(3)
    @Test
    public void testFindAlleHaltestellen()
    {
        List<Haltestelle> haltestellen = new ArrayList<>(haltstelleDBAccess.getAll());

        System.out.println(haltestellen);

        assertNotNull(haltestellen);
        assertTrue(haltestellen.size() >= 2, "Es sollten mindestens 2 Haltestellen vorhanden sein");

        boolean containsZweibruecken = haltestellen.stream()
                .anyMatch(h -> "Zweibrücken HS".equals(h.getName()));

        boolean containsKaiserslautern = haltestellen.stream()
                .anyMatch(h -> "Kaiserslautern HS".equals(h.getName()));

        assertTrue(containsZweibruecken, "Zweibrücken HS sollte in der Liste der Haltestellen sein");
        assertTrue(containsKaiserslautern, "Kaiserslautern HS sollte in der Liste der Haltestellen sein");
    }

    @Order(4)
    @Test
    public void testUpdateHaltestelle()
    {
        Position position = new Position(30.4, 45.6);
        Haltestelle haltestelle = haltstelleDBAccess.getById(1);
        haltestelle.setName("Pirmasens HS");
        haltestelle.setStadt("Pirmasens");
        haltestelle.setPosition(position);

        System.out.println(haltestelle);

        assertEquals("Pirmasens HS", haltestelle.getName());
        assertEquals("Pirmasens", haltestelle.getStadt());
        assertEquals(position, haltestelle.getPosition());
    }


    @Order(5)
    @Test
    public void testDeleteHaltestelle()
    {
        Haltestelle haltestelle = haltstelleDBAccess.getAll().stream()
                .filter(h -> "Kaiserslautern HS".equals(h.getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test-Haltestelle 'Kaiserslautern HS' nicht gefunden"));

        System.out.println(haltestelle);

        boolean deleted = haltstelleDBAccess.delete(haltestelle.getId());

        assertTrue(deleted, "Die Haltestelle sollte gelöscht werden können");
    }
}
