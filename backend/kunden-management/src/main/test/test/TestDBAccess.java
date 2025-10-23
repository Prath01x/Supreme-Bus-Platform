package test;

import model.Kunde;
import model.KundeDBAccess;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDBAccess {
    private static KundeDBAccess dbAccess;

    @BeforeAll
    public static void setup() {
        dbAccess = KundeDBAccess.getInstance();
    }

    @Test
    public void testFindUserById_existingUser() {
        // Voraussetzung: Ein Kunde mit ID 1 existiert bereits in der Datenbank
        Kunde kunde = dbAccess.getKundeById(1);
        assertEquals(1, kunde.getId());
        assertNotNull(kunde.getBenutzername());
        System.out.println(kunde);
    }
}
