package de.route404.busflotten;


import de.route404.busflotten.model.HaltstelleDBAccess;
import de.route404.busflotten.model.entities.Haltestelle;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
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
    private HaltstelleDBAccess dbAccess;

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
        Haltestelle haltestelle1 = dbAccess.createHaltestelle("Zweibrücken HS", "Zweibruecken", BigDecimal.valueOf(10.3), BigDecimal.valueOf(11.4));
        Haltestelle haltestelle2 = dbAccess.createHaltestelle("Kaiserslautern HS", "Kaiserslautern", BigDecimal.valueOf(30.4), BigDecimal.valueOf(45.6));

        System.out.println(haltestelle1);
        System.out.println(haltestelle2);

        assertNotNull(haltestelle1);
        assertNotNull(haltestelle2);
    }
    
    @Order(2)
    @Test
    public void testFindHaltestelleById()
    {
        Haltestelle haltestelle = dbAccess.getHaltestelleById(1);

        System.out.println(haltestelle);
        
        assertEquals(1, haltestelle.getId());
        assertNotNull(haltestelle);
    }
    
    @Order(3)
    @Test
    public void testFindAlleHaltestellen()
    {
        List<Haltestelle> haltestellen = new ArrayList<>(dbAccess.getAlleHaltestellen());

        System.out.println(haltestellen);
        
        assertNotNull(haltestellen);
        assertEquals(2, haltestellen.size());
    }

    @Order(4)
    @Test
    public void testUpdateHaltestelle()
    {
        Haltestelle haltestelle = dbAccess.updateHaltestelle(
                1,
                "Pirmasens HS",
                "Pirmasens",
                BigDecimal.valueOf(23.3),
                BigDecimal.valueOf(34.5)
        );

        assertEquals("Pirmasens HS", haltestelle.getName());
        assertEquals("Pirmasens", haltestelle.getStadt());

        // lat = 23.3
        assertEquals(23.3, haltestelle.getPosition().getLatitude(), 0.00001);

        // lon = 34.5
        assertEquals(34.5, haltestelle.getPosition().getLongitude(), 0.00001);
    }


    @Order(5)
    @Test
    public void testDeleteHaltestelle()
    {
        Haltestelle haltestelle = dbAccess.getHaltestelleById(1);

        System.out.println(haltestelle);

        assertEquals(1, haltestelle.getId());
        assertNotNull(haltestelle);

        boolean deleted = dbAccess.deleteHaltestelle(1);

        assertTrue(deleted);
    }
}
