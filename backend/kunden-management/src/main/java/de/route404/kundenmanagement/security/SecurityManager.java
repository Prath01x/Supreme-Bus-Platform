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
     *
     * @param token - Der Token aus dem Authorization Header
     * @return SessionInfo wenn gültig, sonst null
     */
    public SessionInfo validateToken(String token) {
        // Null-Check
        if (token == null || token.trim().isEmpty()) {
            System.out.println("Token ist null oder leer");
            return null;
        }

        // "Bearer " Prefix entfernen falls vorhanden
        String cleanToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        // Sesion aus Map holen
        SessionInfo session = activeSessions.get(cleanToken);

        if (session == null) {
            System.out.println("Token nicht gefunden: " + cleanToken);
            return null;
        }

        // Prüfen ob Token abgelaufen ist
        if (session.getExpiresAt().isBefore(Instant.now())) {
            System.out.println("Token abgelaufen für User: " + session.getBenutzername());
            activeSessions.remove(cleanToken);  // Abgelaufene Session löschen
            return null;
        }

        // Alles gut Token ist gültig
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
}