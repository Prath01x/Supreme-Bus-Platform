package de.route404.kundenmanagement;
import de.route404.kundenmanagement.security.SecurityManager;
import de.route404.kundenmanagement.security.SessionInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests für SecurityManager.
 * Testet Token-Verwaltung, Rate Limiting und Session-Management.
 */
class SecurityManagerTest {

    private SecurityManager securityManager;

    private static final String TEST_USERNAME = "testuser";
    private static final Integer TEST_KUNDE_ID = 1;

    @BeforeEach
    void setUp() {
        securityManager = new SecurityManager();
    }

    // ========== TOKEN CREATION & VALIDATION ==========

    @Test
    @DisplayName("Token wird erfolgreich erstellt")
    void testCreateSession() {
        // Act
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Assert
        assertNotNull(token, "Token sollte nicht null sein");
        assertEquals(32, token.length(), "Token sollte 32 Zeichen lang sein");
    }

    @Test
    @DisplayName("Token ist nach Erstellung gültig")
    void testValidateToken_Valid() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        SessionInfo session = securityManager.validateToken("Bearer " + token);

        // Assert
        assertNotNull(session, "SessionInfo sollte nicht null sein");
        assertEquals(TEST_KUNDE_ID, session.getKundeId());
        assertEquals(TEST_USERNAME, session.getBenutzername());
        assertFalse(session.isOperator());
    }

    @Test
    @DisplayName("Ungültiger Token wird abgelehnt")
    void testValidateToken_Invalid() {
        // Act
        SessionInfo session = securityManager.validateToken("Bearer invalidtoken123");

        // Assert
        assertNull(session, "SessionInfo sollte null sein für ungültigen Token");
    }

    @Test
    @DisplayName("Null-Token wird abgelehnt")
    void testValidateToken_Null() {
        // Act
        SessionInfo session = securityManager.validateToken(null);

        // Assert
        assertNull(session, "SessionInfo sollte null sein für null-Token");
    }

    @Test
    @DisplayName("Leerer Token wird abgelehnt")
    void testValidateToken_Empty() {
        // Act
        SessionInfo session = securityManager.validateToken("");

        // Assert
        assertNull(session, "SessionInfo sollte null sein für leeren Token");
    }

    // ========== TOKEN REFRESH ==========

    @Test
    @DisplayName("Token wird bei Validierung automatisch verlängert")
    void testTokenRefresh() throws InterruptedException {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);
        SessionInfo session1 = securityManager.validateToken("Bearer " + token);
        Instant expiresAt1 = session1.getExpiresAt();

        // Act - Warte kurz und validiere nochmal
        Thread.sleep(100);
        SessionInfo session2 = securityManager.validateToken("Bearer " + token);
        Instant expiresAt2 = session2.getExpiresAt();

        // Assert
        assertTrue(expiresAt2.isAfter(expiresAt1),
                "Token sollte verlängert worden sein");
    }

    // ========== LOGOUT ==========

    @Test
    @DisplayName("Token wird durch Logout ungültig")
    void testInvalidateSession() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        securityManager.invalidateSession("Bearer " + token);
        SessionInfo session = securityManager.validateToken("Bearer " + token);

        // Assert
        assertNull(session, "Token sollte nach Logout ungültig sein");
    }

    @Test
    @DisplayName("Alle Sessions können gleichzeitig gelöscht werden")
    void testInvalidateAllSessions() {
        // Arrange
        String token1 = securityManager.createSession(1, "user1", false);
        String token2 = securityManager.createSession(2, "user2", false);
        String token3 = securityManager.createSession(3, "user3", true);

        // Act
        securityManager.invalidateAllSessions();

        // Assert
        assertNull(securityManager.validateToken("Bearer " + token1));
        assertNull(securityManager.validateToken("Bearer " + token2));
        assertNull(securityManager.validateToken("Bearer " + token3));
        assertEquals(0, securityManager.getActiveSessionCount());
    }

    // ========== OPERATOR CHECK ==========

    @Test
    @DisplayName("Operator-Flag wird korrekt gespeichert")
    void testOperatorFlag() {
        // Arrange
        String customerToken = securityManager.createSession(1, "customer", false);
        String operatorToken = securityManager.createSession(2, "operator", true);

        // Act
        boolean isCustomerOperator = securityManager.isOperator("Bearer " + customerToken);
        boolean isOperatorOperator = securityManager.isOperator("Bearer " + operatorToken);

        // Assert
        assertFalse(isCustomerOperator, "Customer sollte kein Operator sein");
        assertTrue(isOperatorOperator, "Operator sollte Operator sein");
    }

    @Test
    @DisplayName("requireOperator wirft Exception für normalen Kunden")
    void testRequireOperator_Customer() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act & Assert
        assertThrows(SecurityException.class,
                () -> securityManager.requireOperator("Bearer " + token),
                "Sollte Exception werfen für nicht-Operator");
    }

    @Test
    @DisplayName("requireOperator wirft keine Exception für Operator")
    void testRequireOperator_Operator() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, true);

        // Act & Assert
        assertDoesNotThrow(
                () -> securityManager.requireOperator("Bearer " + token),
                "Sollte keine Exception werfen für Operator");
    }

    // ========== RATE LIMITING ==========

    @Test
    @DisplayName("Login ist initial erlaubt")
    void testRateLimiting_InitiallyAllowed() {
        // Act
        boolean allowed = securityManager.isLoginAllowed(TEST_USERNAME);

        // Assert
        assertTrue(allowed, "Login sollte initial erlaubt sein");
    }

    @Test
    @DisplayName("Nach 5 Fehlversuchen wird Login gesperrt")
    void testRateLimiting_LockedAfterFiveAttempts() {
        // Act - 5 Fehlversuche
        for (int i = 0; i < 5; i++) {
            securityManager.registerFailedLogin(TEST_USERNAME);
        }
        boolean allowed = securityManager.isLoginAllowed(TEST_USERNAME);

        // Assert
        assertFalse(allowed, "Login sollte nach 5 Fehlversuchen gesperrt sein");
    }

    @Test
    @DisplayName("Login wird nach 4 Fehlversuchen noch nicht gesperrt")
    void testRateLimiting_NotLockedAfterFourAttempts() {
        // Act - 4 Fehlversuche
        for (int i = 0; i < 4; i++) {
            securityManager.registerFailedLogin(TEST_USERNAME);
        }
        boolean allowed = securityManager.isLoginAllowed(TEST_USERNAME);

        // Assert
        assertTrue(allowed, "Login sollte nach 4 Fehlversuchen noch erlaubt sein");
    }

    @Test
    @DisplayName("Erfolgreicher Login setzt Fehlversuche zurück")
    void testRateLimiting_ResetOnSuccess() {
        // Arrange - 3 Fehlversuche
        for (int i = 0; i < 3; i++) {
            securityManager.registerFailedLogin(TEST_USERNAME);
        }

        // Act - Erfolgreicher Login
        securityManager.registerSuccessfulLogin(TEST_USERNAME);
        boolean allowed = securityManager.isLoginAllowed(TEST_USERNAME);

        // Assert
        assertTrue(allowed, "Login sollte nach erfolgreichem Login wieder erlaubt sein");

        // Weiterer Test - sollte wieder 5 Versuche erlauben
        for (int i = 0; i < 4; i++) {
            securityManager.registerFailedLogin(TEST_USERNAME);
        }
        assertTrue(securityManager.isLoginAllowed(TEST_USERNAME),
                "Sollte wieder 5 Versuche erlauben nach Reset");
    }

    @Test
    @DisplayName("Rate Limiting gilt pro Username")
    void testRateLimiting_PerUsername() {
        // Act - 5 Fehlversuche für user1
        for (int i = 0; i < 5; i++) {
            securityManager.registerFailedLogin("user1");
        }

        // Assert
        assertFalse(securityManager.isLoginAllowed("user1"),
                "user1 sollte gesperrt sein");
        assertTrue(securityManager.isLoginAllowed("user2"),
                "user2 sollte noch erlaubt sein");
    }

    // ========== UTILITY METHODS ==========

    @Test
    @DisplayName("getKundeId gibt korrekte ID zurück")
    void testGetKundeId() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        Integer kundeId = securityManager.getKundeId("Bearer " + token);

        // Assert
        assertEquals(TEST_KUNDE_ID, kundeId, "KundeId sollte korrekt sein");
    }

    @Test
    @DisplayName("getKundeId wirft Exception für ungültigen Token")
    void testGetKundeId_InvalidToken() {
        // Act & Assert
        assertThrows(SecurityException.class,
                () -> securityManager.getKundeId("Bearer invalidtoken"),
                "Sollte Exception werfen für ungültigen Token");
    }

    @Test
    @DisplayName("getBenutzername gibt korrekten Username zurück")
    void testGetBenutzername() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        String username = securityManager.getBenutzername("Bearer " + token);

        // Assert
        assertEquals(TEST_USERNAME, username, "Username sollte korrekt sein");
    }

    @Test
    @DisplayName("getBenutzername gibt null für ungültigen Token")
    void testGetBenutzername_InvalidToken() {
        // Act
        String username = securityManager.getBenutzername("Bearer invalidtoken");

        // Assert
        assertNull(username, "Username sollte null sein für ungültigen Token");
    }

    @Test
    @DisplayName("getActiveSessionCount zählt Sessions korrekt")
    void testGetActiveSessionCount() {
        // Arrange
        assertEquals(0, securityManager.getActiveSessionCount(),
                "Initial sollten 0 Sessions aktiv sein");

        // Act - Erstelle 3 Sessions
        securityManager.createSession(1, "user1", false);
        securityManager.createSession(2, "user2", false);
        securityManager.createSession(3, "user3", true);

        // Assert
        assertEquals(3, securityManager.getActiveSessionCount(),
                "Sollte 3 aktive Sessions zählen");
    }

    @Test
    @DisplayName("requireValidToken wirft Exception für ungültigen Token")
    void testRequireValidToken_Invalid() {
        // Act & Assert
        assertThrows(SecurityException.class,
                () -> securityManager.requireValidToken("Bearer invalidtoken"),
                "Sollte Exception werfen für ungültigen Token");
    }

    @Test
    @DisplayName("requireValidToken wirft keine Exception für gültigen Token")
    void testRequireValidToken_Valid() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act & Assert
        assertDoesNotThrow(
                () -> securityManager.requireValidToken("Bearer " + token),
                "Sollte keine Exception werfen für gültigen Token");
    }

    // ========== BEARER PREFIX ==========

    @Test
    @DisplayName("Token funktioniert mit Bearer Prefix")
    void testTokenWithBearerPrefix() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        SessionInfo session = securityManager.validateToken("Bearer " + token);

        // Assert
        assertNotNull(session, "Token mit Bearer Prefix sollte funktionieren");
    }

    @Test
    @DisplayName("Token funktioniert ohne Bearer Prefix")
    void testTokenWithoutBearerPrefix() {
        // Arrange
        String token = securityManager.createSession(TEST_KUNDE_ID, TEST_USERNAME, false);

        // Act
        SessionInfo session = securityManager.validateToken(token);

        // Assert
        assertNotNull(session, "Token ohne Bearer Prefix sollte funktionieren");
    }
}