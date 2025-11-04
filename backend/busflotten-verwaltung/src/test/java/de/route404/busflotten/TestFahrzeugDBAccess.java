package de.route404.busflotten;

import de.route404.busflotten.model.FahrzeugDBAccess;
import de.route404.busflotten.model.entities.Fahrzeug;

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
public class TestFahrzeugDBAccess {

    @Autowired
    private FahrzeugDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3309/fahrzeuge_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM fahrt");
            stmt.executeUpdate("DELETE FROM fahrzeug");
            stmt.executeUpdate("ALTER TABLE fahrzeug AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Order(1)
    @Test
    public void testCreateFahrzeug()
    {
        Fahrzeug fahrzeug1 = dbAccess.createFahrzeug("ZW-HS-2025", "Modell 1", 4, "Sitzheizung");
        Fahrzeug fahrzeug2 = dbAccess.createFahrzeug("KL-HS-2025", "Modell 2", 2, "Lenkradheizung");

        System.out.println(fahrzeug1);
        System.out.println(fahrzeug2);

        assertNotNull(fahrzeug1);
        assertNotNull(fahrzeug2);
    }

    @Order(2)
    @Test
    public void testFindFahrzeugById()
    {
        Fahrzeug fahrzeug = dbAccess.getFahrzeugById(1);

        System.out.println(fahrzeug);

        assertEquals(1, fahrzeug.getId());
        assertNotNull(fahrzeug);
    }

    @Order(3)
    @Test
    public void testFindAlleFahrzeuge()
    {
        List<Fahrzeug> fahrzeuge = new ArrayList<>(dbAccess.getAlleFahrzeuge());

        System.out.println(fahrzeuge);

        assertNotNull(fahrzeuge);
        assertEquals(2, fahrzeuge.size());
    }

    @Order(4)
    @Test
    public void testUpdateFahrzeug()
    {
        Fahrzeug fahrzeug = dbAccess.updateFahrzeug(1, "PS-HS-2025", "Modell3", 6, "Gurtheizung");

        System.out.println(fahrzeug);

        assertEquals("PS-HS-2025", fahrzeug.getKennzeichen());
        assertEquals("Modell3", fahrzeug.getModell());
        assertEquals(6, fahrzeug.getSitze());
        assertEquals("Gurtheizung", fahrzeug.getAusstattung());
    }

    @Order(5)
    @Test
    public void testDeleteFahrzeug()
    {
        Fahrzeug fahrzeug = dbAccess.getFahrzeugById(1);

        System.out.println(fahrzeug);

        assertEquals(1, fahrzeug.getId());
        assertNotNull(fahrzeug);

        boolean deleted = dbAccess.deleteFahrzeug(1);

        assertTrue(deleted);
    }
}
