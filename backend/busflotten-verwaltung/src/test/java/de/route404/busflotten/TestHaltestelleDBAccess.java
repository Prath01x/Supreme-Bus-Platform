package de.route404.busflotten;


import de.route404.busflotten.model.HaltestelleDBAccess;
import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestHaltestelleDBAccess {

    @Autowired
    private HaltestelleDBAccess haltstelleDBAccess;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3309/fahrzeuge_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM haltestelle");
            stmt.executeUpdate("ALTER TABLE haltestelle AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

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
        assertEquals(2, haltestellen.size());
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
        Haltestelle haltestelle = haltstelleDBAccess.getById(1);

        System.out.println(haltestelle);

        assertEquals(1, haltestelle.getId());
        assertNotNull(haltestelle);

        boolean deleted = haltstelleDBAccess.delete(1);

        assertTrue(deleted);
    }
}
