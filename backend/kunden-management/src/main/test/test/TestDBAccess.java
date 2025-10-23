package test;

import model.Kunde;
import model.KundeDBAccess;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDBAccess {
    private static KundeDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        dbAccess = KundeDBAccess.getInstance();
    }

    @Test
    public void testFindUserById() {
        // Voraussetzung: Ein Kunde mit ID 1 existiert bereits in der Datenbank
        Kunde kunde = dbAccess.getKundeById(1);
        assertEquals(1, kunde.getId());
        assertNotNull(kunde.getBenutzername());
        System.out.println(kunde);
    }

    @Test
    public void testFindAllUsers() {
        List<Kunde> kunden = new ArrayList<>(dbAccess.getAlleKunden());
        System.out.println(kunden);
    }

    @Test
    public void createKunde() {
        Kunde kunde = dbAccess.createKunde("fipf1001","Dunzweiler","Finn","Pfaff","fipf1001@stud.hs-kl.de","Am Südhang 26","66916","Dunzweiler",false);
        assertNotNull(kunde);

    }

    @Test
    public void findKundeByNameAndPassword() {
        Kunde kunde = dbAccess.findKundeByNameAndPassword("fipf1001", "Dunzweiler");
        System.out.println(kunde);
        assertNotNull(kunde);
    }

//    @Test
//    public void deleteKunde() {
//        assert(dbAccess.deleteKunde(14));
//    }
}
