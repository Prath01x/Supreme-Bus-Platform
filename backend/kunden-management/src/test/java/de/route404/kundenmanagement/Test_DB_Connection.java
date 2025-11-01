package de.route404.kundenmanagement;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class Test_DB_Connection {

    private static EntityManagerFactory emf;

    @BeforeAll
    static void init() {
        emf = Persistence.createEntityManagerFactory("kunden_db");
    }

    @AfterAll
    static void close() {
        if (emf != null && emf.isOpen()) emf.close();
    }

    @Test
    void testDatabaseConnection() {
        assertNotNull(emf, "EntityManagerFactory darf nicht null sein");

        EntityManager em = null;
        try {
            em = emf.createEntityManager();
            em.getTransaction().begin();
            em.createNativeQuery("SELECT 1").getSingleResult();
            em.getTransaction().commit();
        } catch (Exception e) {
            fail("Verbindung zur kunden_db fehlgeschlagen: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }
}

