package de.route404.kundenmanagement;

import de.route404.kundenmanagement.model.Kunde;
import de.route404.kundenmanagement.model.KundeDBAccess;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest
public class TestDBAccess {

    @Autowired
    private KundeDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        try( Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3307/kunden_db", "root", "")) {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("DELETE FROM kunde");
            stmt.executeUpdate("ALTER TABLE kunde AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Order(1)
    @Test
    public void createKunde() {
        Kunde kunde = dbAccess.createKunde("fipf1001","test1","Finn","Pfaff","fipf1001@stud.hs-kl.de","Am Südhang 26","66916","Dunzweiler",false);
        Kunde kunde1 = dbAccess.createKunde("test2","test1","Finn","Pfaff","fipf10011@stud.hs-kl.de","Am Südhang 26","66916","Dunzweiler",false);
        System.out.println(kunde);
        assertNotNull(kunde);
        assertNotNull(kunde1);

    }
    @Order(2)
    @Test
    public void testFindUserById() {
        // Voraussetzung: Ein Kunde mit ID 1 existiert bereits in der Datenbank
        Kunde kunde = dbAccess.getKundeById(1);
        assertEquals(1, kunde.getId());
        assertNotNull(kunde.getBenutzername());
        System.out.println(kunde);
    }
    @Order(3)
    @Test
    public void testFindAllUsers() {
        List<Kunde> kunden = new ArrayList<>(dbAccess.getAlleKunden());
        System.out.println(kunden);
    }


    @Order(4)
    @Test
    public void findKundeByNameAndPassword() {
        Kunde kunde = dbAccess.findKundeByNameAndPassword("fipf1001", "test1");
        System.out.println(kunde);
        assertNotNull(kunde);
    }
    @Order(5)
    @Test
    public void deleteKunde() {
        assert(dbAccess.deleteKunde(2));
    }
}
