package de.route404.kundenmanagement.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SecurityManager verwaltet alle aktiven Sessions/Tokens
 * Funktionen:
 * - Token erstellen beim Login
 * - Token validieren bei jedem Request
 * - Prüfen ob user Operator ist
 * - Logout (Token löschen)
 * Tokens werden im RAM gespeichert (ConcurrentHashMap) - geht verloren beim Neustart,
 */
@Component
public class SecurityManager {

    // Speichert alle aktiven Sessions: Token -> SessionInfo
    private final Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();

    // Token ist eine Stunde gültig - danach muss User sich neu einlogen
   // private static final long TOKEN_VALIDITY_HOURS = 1;
    // Token ist 2 Minute gültig - NUR FÜR TESTING!
    private static final long TOKEN_VALIDITY_MINUTES = 2;
    // Speichert Login-Versuche: Username -> LoginAttempt
    private final Map<String, LoginAttempt> loginAttempts = new ConcurrentHashMap<>();

    // Rate Limiting Konstanten
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MINUTES = 15;

    /**
     * Erstellt eine neue Session für einen User nach erfolgreichem Login.
     * Generiert einen zufälligen Token (UUID ohne Bindestriche).
     *
     * @param kundeId - ID vom User aus der Datenbank
     * @param benutzername - Username (für Logs)
     * @param isOperator - true = Admin, false = normaler Kunde
     * @return Token als String (32 Zeichen)
     */
    public String createSession(Integer kundeId, String benutzername, boolean isOperator) {
        // Zufälligen Token generieren
        String token = generateToken();

        // Timestamps berechnen
        Instant now = Instant.now();
        Instant expires = now.plus(TOKEN_VALIDITY_MINUTES /*TOKEN_VALIDITY_HOURS*/, ChronoUnit.MINUTES/*ChronoUnit.HOURS*/);

        // SessionInfo Objekt erstellen mit allen Infos
        SessionInfo session = new SessionInfo(kundeId, benutzername, isOperator, now, expires);

        // In Map speichern
        activeSessions.put(token, session);

        System.out.println("Session erstellt für User: " + benutzername +
                " (Operator: " + isOperator + ") - Token: " + token);

        return token;
    }

    /**
     * Validiert einen Token und gibt die SessionInfo zurück wenn gültig.
     * Prüft auch ob Token abgelaufen ist.
     * Verlängert den Token automatisch bei Aktivität.
     *
     * @param token - Der Token aus dem Authorization Header
     * @return SessionInfo wenn gültig, sonst null
     */
    public SessionInfo validateToken(String token) {
        // Null-Check
        if (token == null || token.trim().isEmpty()) {
            System.out.println("❌ Token ist null oder leer");
            return null;
        }

        // "Bearer " Prefix entfernen falls vorhanden
        String cleanToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        // Session aus Map holen
        SessionInfo session = activeSessions.get(cleanToken);

        if (session == null) {
            System.out.println("❌ Token nicht gefunden: " + cleanToken);
            return null;
        }

        // Prüfen ob Token abgelaufen ist
        Instant now = Instant.now();
        if (session.getExpiresAt().isBefore(now)) {
            System.out.println("⏰ Token abgelaufen für User: " + session.getBenutzername()
                    + " (Inaktiv seit: " + session.getLastActivity() + ")");
            activeSessions.remove(cleanToken);
            return null;
        }

        // TOKEN REFRESH: Verlängere Token bei Aktivität
        Instant newExpiry = now.plus(/*TOKEN_VALIDITY_HOURS*/TOKEN_VALIDITY_MINUTES, /*ChronoUnit.HOURS*/ChronoUnit.MINUTES); // ZUM TESTEN MINUTES
        session.refreshToken(newExpiry);

        System.out.println("🔄 Token verlängert für User: " + session.getBenutzername()
                + " bis " + newExpiry);

        return session;
    }

    /**
     * Wirft eine Exception wenn der Token ungültig ist.
     * Wird verwendet um Endpoints zu schützen die Auth brauchen.
     *
     * @param token - Token aus dem Request Header
     * @throws SecurityException wenn Token ungültig oder abgelaufen
     */
    public void requireValidToken(String token) {
        if (validateToken(token) == null) {
            throw new SecurityException("Invalid or expired token - bitte neu einloggen");
        }
    }

    /**
     * Wirft eine Exception wenn der User kein Operator ist.
     * Wird verwendet um Admin-Endpoints zu schützen (z.B. Fahrzeuge anlegen).
     *
     * @param token - Token aus dem Request Header
     * @throws SecurityException wenn kein Operator oder Token ungültig
     */
    public void requireOperator(String token) {
        SessionInfo session = validateToken(token);

        if (session == null) {
            throw new SecurityException("Invalid or expired token");
        }

        if (!session.isOperator()) {
            throw new SecurityException("Operator rechte erforderlich - du bist nur Kunde");
        }
    }

    /**
     * Holt die Kunden-ID aus dem Token.
     * Praktisch um den aktuellen User zu identifizieren.
     *
     * @param token - Token aus dem Request Header
     * @return Kunden-ID
     * @throws SecurityException wenn Token ungültig
     */
    public Integer getKundeId(String token) {
        SessionInfo session = validateToken(token);

        if (session == null) {
            throw new SecurityException("Invalid or expired token");
        }

        return session.getKundeId();
    }

    /**
     * Prüft ob der User Operator-Rechte hat.
     * Gibt nur true/false zurück, wirft keine Exception.
     *
     * @param token - Token aus dem Request Header
     * @return true wenn Operator, sonst false (auch wenn Token ungültig)
     */
    public boolean isOperator(String token) {
        SessionInfo session = validateToken(token);
        return session != null && session.isOperator();
    }

    /**
     * Logout - löscht die Session.
     * User muss sich danach neu einloggen.
     *
     * @param token - Token der gelöscht werden soll
     */
    public void invalidateSession(String token) {
        // "Bearer " wegmachen
        String cleanToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        SessionInfo session = activeSessions.remove(cleanToken);

        if (session != null) {
            System.out.println("Logout erfolgreich für User: " + session.getBenutzername());
        } else {
            System.out.println(" Token zum Löschen nicht gefunden: " + cleanToken);
        }
    }



    // Aktuell ungenutzt die ggf. verwednet werden können
    /**
     * Löscht ALLE Sessions für Testing oder wenn man
     * alle User rausschmeissen will.
     */
    public void invalidateAllSessions() {
        int count = activeSessions.size();
        activeSessions.clear();
        System.out.println("🧹 Alle " + count + " Sessions gelöscht");
    }

    /**
     * Generiert einen zufälligen Token mit UUID.
     * Bindestriche werden entfernt damit der Token kürzer ist.
     *
     * @return 32 Zeichen langer Token (hex)
     */
    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Gibt die anzahl aktiver Sessions zurück.
     * @return Anzahl aktiver Sessions
     */
    public int getActiveSessionCount() {
        return activeSessions.size();
    }

    /**
     * Gibt den Benutzernamen vom aktuellen User zurück.
     * @param token - Token aus dem Request Header
     * @return Benutzername oder null wenn ungültig
     */
    public String getBenutzername(String token) {
        SessionInfo session = validateToken(token);
        return session != null ? session.getBenutzername() : null;
    }


    /**
     * Prüft ob Login erlaubt ist (Rate Limiting).
     *
     * @param username - Username der sich einloggen will
     * @return true wenn Login erlaubt, false wenn gesperrt
     */
    public boolean isLoginAllowed(String username) {
        LoginAttempt attempt = loginAttempts.get(username);

        if (attempt == null) {
            return true;  // Noch kein Versuch - erlaubt
        }

        if (attempt.isLocked()) {
            long remainingSeconds = java.time.Duration.between(
                    Instant.now(),
                    attempt.getLockedUntil()
            ).getSeconds();

            System.out.println("🔒 Login gesperrt für User: " + username
                    + " noch " + (remainingSeconds / 60) + " Minuten");
            return false;
        }

        return true;
    }

    /**
     * Registriert einen fehlgeschlagenen Login-Versuch.
     *
     * @param username - Username mit falschem Passwort
     */
    public void registerFailedLogin(String username) {
        LoginAttempt attempt = loginAttempts.computeIfAbsent(
                username,
                k -> new LoginAttempt(username)
        );

        attempt.registerFailedAttempt();

        System.out.println("❌ Fehlversuch " + attempt.getFailedAttempts()
                + "/" + MAX_LOGIN_ATTEMPTS + " für User: " + username);

        if (attempt.isLocked()) {
            System.out.println("🔒 Account gesperrt für " + LOCKOUT_DURATION_MINUTES + " Minuten!");
        }
    }

    /**
     * Registriert erfolgreichen Login (setzt Fehlversuche zurück).
     *
     * @param username - Username der erfolgreich eingeloggt ist
     */
    public void registerSuccessfulLogin(String username) {
        LoginAttempt attempt = loginAttempts.get(username);
        if (attempt != null) {
            attempt.reset();
            System.out.println("✅ Login-Zähler zurückgesetzt für User: " + username);
        }
    }
}