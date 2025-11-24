package de.route404.kundenmanagement;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TestDBConnection extends IntegrationTestBase {

    @PersistenceContext
    private EntityManager em;

    @Test
    void testDatabaseConnection() {
        assertNotNull(em, "EntityManager darf nicht null sein");

        try {
            Object result = em.createNativeQuery("SELECT 1").getSingleResult();
            assertNotNull(result);
        } catch (Exception e) {
            fail("DB-Verbindung fehlgeschlagen: " + e.getMessage());
        }
    }
}

