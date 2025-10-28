package de.route404.ticketshop.model;

import de.route404.ticketshop.model.enums.BuchungsStatus;
import de.route404.ticketshop.model.enums.ReservierungsStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testklasse für die JPA Entity-Modelle des Ticket-Shop Services.
 * 
 * Diese Tests überprüfen:
 * - Datenbankverbindung
 * - CRUD-Operationen für alle Entities
 * - Bidirektionale Beziehungen
 * - ENUM-Mappings
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EntityModelTest {

    private static EntityManagerFactory emf;
    private EntityManager em;

    @BeforeAll
    static void init() {
        System.out.println("=== Initialisiere EntityManagerFactory ===");
        emf = Persistence.createEntityManagerFactory("ticketshop_db");
        assertNotNull(emf, "EntityManagerFactory darf nicht null sein");
        System.out.println("✓ EntityManagerFactory erfolgreich erstellt");
    }

    @AfterAll
    static void close() {
        System.out.println("=== Schließe EntityManagerFactory ===");
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("✓ EntityManagerFactory geschlossen");
        }
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
    }

    @AfterEach
    void tearDown() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("Test 1: Datenbankverbindung")
    void testDatabaseConnection() {
        System.out.println("\n--- Test 1: Datenbankverbindung ---");
        
        assertNotNull(em, "EntityManager darf nicht null sein");
        
        try {
            em.getTransaction().begin();
            Object result = em.createNativeQuery("SELECT 1").getSingleResult();
            em.getTransaction().commit();
            
            assertNotNull(result, "Datenbankabfrage sollte ein Ergebnis liefern");
            System.out.println("✓ Datenbankverbindung erfolgreich");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Verbindung zur bestellungen_db fehlgeschlagen: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    @DisplayName("Test 2: Buchung erstellen und speichern")
    void testCreateBuchung() {
        System.out.println("\n--- Test 2: Buchung erstellen ---");
        
        try {
            em.getTransaction().begin();
            
            // Buchung erstellen
            Buchung buchung = new Buchung(
                "test1",
                new BigDecimal("99.99"),
                BuchungsStatus.Pending
            );
            buchung.setBuchungsdatum(LocalDateTime.now());
            
            em.persist(buchung);
            em.getTransaction().commit();
            
            assertNotNull(buchung.getId(), "Buchung sollte eine ID haben");
            System.out.println("✓ Buchung erstellt mit ID: " + buchung.getId());
            System.out.println("  - Kunde: " + buchung.getKundenId());
            System.out.println("  - Preis: " + buchung.getGesamtpreis());
            System.out.println("  - Status: " + buchung.getBuchungsstatus());
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Fehler beim Erstellen der Buchung: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    @DisplayName("Test 3: Buchung mit Buchungsposten")
    void testBuchungMitBuchungsposten() {
        System.out.println("\n--- Test 3: Buchung mit Buchungsposten ---");
        
        try {
            em.getTransaction().begin();
            
            // Buchung erstellen
            Buchung buchung = new Buchung(
                "test2",
                new BigDecimal("149.99"),
                BuchungsStatus.Confirmed
            );
            
            // Buchungsposten hinzufügen
            Buchungsposten posten1 = new Buchungsposten(101, new BigDecimal("74.99"));
            posten1.setRabattAngewandt(new BigDecimal("5.00"));
            
            Buchungsposten posten2 = new Buchungsposten(102, new BigDecimal("75.00"));
            posten2.setRabattAngewandt(new BigDecimal("0.00"));
            
            buchung.addBuchungsposten(posten1);
            buchung.addBuchungsposten(posten2);
            
            em.persist(buchung);
            em.getTransaction().commit();
            
            assertNotNull(buchung.getId(), "Buchung sollte eine ID haben");
            assertEquals(2, buchung.getBuchungsposten().size(), "Buchung sollte 2 Posten haben");
            System.out.println("✓ Buchung mit 2 Buchungsposten erstellt");
            System.out.println("  - Buchung ID: " + buchung.getId());
            System.out.println("  - Posten 1 ID: " + posten1.getId() + " (Fahrt: " + posten1.getFahrtId() + ")");
            System.out.println("  - Posten 2 ID: " + posten2.getId() + " (Fahrt: " + posten2.getFahrtId() + ")");
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Fehler beim Erstellen der Buchung mit Posten: " + e.getMessage());
        }
    }

    @Test
    @Order(4)
    @DisplayName("Test 4: Vollständige Buchung mit Sitzplatzreservierung")
    void testVollstaendigeBuchung() {
        System.out.println("\n--- Test 4: Vollständige Buchung mit Sitzplatzreservierung ---");
        
        try {
            em.getTransaction().begin();
            
            // Buchung erstellen
            Buchung buchung = new Buchung(
                "test3",
                new BigDecimal("89.50"),
                BuchungsStatus.Confirmed
            );
            
            // Buchungsposten mit Sitzplatzreservierung
            Buchungsposten posten = new Buchungsposten(201, new BigDecimal("89.50"));
            
            Sitzplatzreservierung reservierung = new Sitzplatzreservierung(
                "A12",
                ReservierungsStatus.Reserved
            );
            
            posten.addSitzplatzreservierung(reservierung);
            buchung.addBuchungsposten(posten);
            
            em.persist(buchung);
            em.getTransaction().commit();
            
            assertNotNull(buchung.getId(), "Buchung sollte eine ID haben");
            assertNotNull(posten.getId(), "Buchungsposten sollte eine ID haben");
            assertNotNull(reservierung.getId(), "Reservierung sollte eine ID haben");
            assertEquals("A12", reservierung.getSitzplatznummer());
            
            System.out.println("✓ Vollständige Buchung erstellt");
            System.out.println("  - Buchung ID: " + buchung.getId());
            System.out.println("  - Posten ID: " + posten.getId());
            System.out.println("  - Reservierung ID: " + reservierung.getId());
            System.out.println("  - Sitzplatz: " + reservierung.getSitzplatznummer());
            System.out.println("  - Status: " + reservierung.getStatus());
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Fehler beim Erstellen der vollständigen Buchung: " + e.getMessage());
        }
    }

    @Test
    @Order(5)
    @DisplayName("Test 5: Versandprotokoll erstellen")
    void testVersandprotokoll() {
        System.out.println("\n--- Test 5: Versandprotokoll ---");
        
        try {
            em.getTransaction().begin();
            
            // Buchung erstellen
            Buchung buchung = new Buchung(
                "test4",
                new BigDecimal("59.99"),
                BuchungsStatus.Confirmed
            );
            
            em.persist(buchung);
            em.flush(); // Sicherstellen, dass Buchung gespeichert ist
            
            // Versandprotokoll erstellen
            Versandprotokoll protokoll = new Versandprotokoll(
                "TICKET-" + System.currentTimeMillis(),
                LocalDateTime.now(),
                "Teststraße 123, 12345 Teststadt"
            );
            protokoll.setBuchung(buchung);
            
            em.persist(protokoll);
            em.getTransaction().commit();
            
            assertNotNull(protokoll.getId(), "Versandprotokoll sollte eine ID haben");
            assertNotNull(protokoll.getTicketnummer(), "Ticketnummer sollte gesetzt sein");
            
            System.out.println("✓ Versandprotokoll erstellt");
            System.out.println("  - Protokoll ID: " + protokoll.getId());
            System.out.println("  - Ticketnummer: " + protokoll.getTicketnummer());
            System.out.println("  - Versanddatum: " + protokoll.getVersandDatumZeit());
            System.out.println("  - Adresse: " + protokoll.getVersandAdresse());
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Fehler beim Erstellen des Versandprotokolls: " + e.getMessage());
        }
    }

    @Test
    @Order(6)
    @DisplayName("Test 6: Buchung lesen und Status ändern")
    void testBuchungLesenUndAendern() {
        System.out.println("\n--- Test 6: Buchung lesen und Status ändern ---");
        
        Integer buchungId = null;
        
        try {
            // Buchung erstellen
            em.getTransaction().begin();
            Buchung buchung = new Buchung(
                "test5",
                new BigDecimal("120.00"),
                BuchungsStatus.Pending
            );
            em.persist(buchung);
            em.getTransaction().commit();
            buchungId = buchung.getId();
            
            System.out.println("✓ Buchung erstellt mit Status: " + buchung.getBuchungsstatus());
            
            // Buchung lesen und ändern
            em.getTransaction().begin();
            Buchung gelesene = em.find(Buchung.class, buchungId);
            assertNotNull(gelesene, "Buchung sollte gefunden werden");
            assertEquals(BuchungsStatus.Pending, gelesene.getBuchungsstatus());
            
            // Status ändern
            gelesene.setBuchungsstatus(BuchungsStatus.Confirmed);
            em.getTransaction().commit();
            
            System.out.println("✓ Status geändert zu: " + gelesene.getBuchungsstatus());
            
            // Verifizieren
            em.clear(); // Cache leeren
            Buchung verifiziert = em.find(Buchung.class, buchungId);
            assertEquals(BuchungsStatus.Confirmed, verifiziert.getBuchungsstatus());
            
            System.out.println("✓ Statusänderung in DB verifiziert");
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            fail("Fehler beim Lesen/Ändern der Buchung: " + e.getMessage());
        }
    }

    @Test
    @Order(7)
    @DisplayName("Test 7: ENUM-Werte testen")
    void testEnumValues() {
        System.out.println("\n--- Test 7: ENUM-Werte ---");
        
        // BuchungsStatus
        assertEquals(3, BuchungsStatus.values().length, "BuchungsStatus sollte 3 Werte haben");
        assertNotNull(BuchungsStatus.valueOf("Confirmed"));
        assertNotNull(BuchungsStatus.valueOf("Cancelled"));
        assertNotNull(BuchungsStatus.valueOf("Pending"));
        System.out.println("✓ BuchungsStatus ENUMs: " + 
            String.join(", ", 
                BuchungsStatus.Confirmed.name(),
                BuchungsStatus.Cancelled.name(),
                BuchungsStatus.Pending.name()
            ));
        
        // ReservierungsStatus
        assertEquals(2, ReservierungsStatus.values().length, "ReservierungsStatus sollte 2 Werte haben");
        assertNotNull(ReservierungsStatus.valueOf("Reserved"));
        assertNotNull(ReservierungsStatus.valueOf("Cancelled"));
        System.out.println("✓ ReservierungsStatus ENUMs: " + 
            String.join(", ", 
                ReservierungsStatus.Reserved.name(),
                ReservierungsStatus.Cancelled.name()
            ));
    }

    @Test
    @Order(8)
    @DisplayName("Test 8: toString() Methoden")
    void testToStringMethods() {
        System.out.println("\n--- Test 8: toString() Methoden ---");
        
        Buchung buchung = new Buchung("test6", new BigDecimal("50.00"), BuchungsStatus.Pending);
        buchung.setId(999);
        String buchungStr = buchung.toString();
        assertTrue(buchungStr.contains("Buchung{"), "toString sollte 'Buchung{' enthalten");
        assertTrue(buchungStr.contains("id=999"), "toString sollte ID enthalten");
        System.out.println("✓ Buchung.toString(): " + buchungStr);
        
        Buchungsposten posten = new Buchungsposten(301, new BigDecimal("25.00"));
        posten.setId(888);
        String postenStr = posten.toString();
        assertTrue(postenStr.contains("Buchungsposten{"), "toString sollte 'Buchungsposten{' enthalten");
        System.out.println("✓ Buchungsposten.toString(): " + postenStr);
        
        Sitzplatzreservierung reservierung = new Sitzplatzreservierung("B5", ReservierungsStatus.Reserved);
        reservierung.setId(777);
        String reservierungStr = reservierung.toString();
        assertTrue(reservierungStr.contains("Sitzplatzreservierung{"), "toString sollte 'Sitzplatzreservierung{' enthalten");
        System.out.println("✓ Sitzplatzreservierung.toString(): " + reservierungStr);
        
        Versandprotokoll protokoll = new Versandprotokoll("TICKET-123", LocalDateTime.now(), "Adresse");
        protokoll.setId(666);
        String protokollStr = protokoll.toString();
        assertTrue(protokollStr.contains("Versandprotokoll{"), "toString sollte 'Versandprotokoll{' enthalten");
        System.out.println("✓ Versandprotokoll.toString(): " + protokollStr);
    }
}
