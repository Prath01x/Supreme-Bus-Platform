package de.route404.kundenmanagement.security;

import java.time.Instant;

/**
 * Speichert alle wichtigen Infos über eine aktive Session.
 * Wird vom SecurityManager verwendet um zu tracken wer gerade eingeloggt ist.
 *
 * Enthält:
 * - kundeId: ID vom User in der Datenbank
 * - benutzername: Username vom User (für Logs praktisch)
 * - isOperator: ob der User Admin-Rechte hat oder nur normaler Kunde ist
 * - createdAt: wann wurde die Session erstellt
 * - expiresAt: wann läuft die Session ab (Standard: 24h)
 */
public class SessionInfo {

    private final Integer kundeId;
    private final String benutzername;
    private final boolean isOperator;  // true = Operator/Admin, false = normaler Kunde
    private final Instant createdAt;
    private final Instant expiresAt;

    /**
     * Konstruktor - erstellt eine neue Session-Info
     *
     * @param kundeId - ID vom User aus der DB
     * @param benutzername - Username (für debugging)
     * @param isOperator - true wenn Admin, sonst false
     * @param createdAt - Zeitpunkt der Erstellung
     * @param expiresAt - Zeitpunkt wann Session ungültig wird
     */
    public SessionInfo(Integer kundeId, String benutzername, boolean isOperator,
                       Instant createdAt, Instant expiresAt) {
        this.kundeId = kundeId;
        this.benutzername = benutzername;
        this.isOperator = isOperator;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    // Getter - brauchen wir um an die Daten ranzukommen

    public Integer getKundeId() {
        return kundeId;
    }

    public String getBenutzername() {
        return benutzername;
    }

    /**
     * Prüft ob der User Operator ist
     * @return true wenn Admin/Operator, sonst false
     */
    public boolean isOperator() {
        return isOperator;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    /**
     * Gibt alle Infos als String zurück - gut für debugging
     */
    @Override
    public String toString() {
        return "SessionInfo{" +
                "kundeId=" + kundeId +
                ", benutzername='" + benutzername + '\'' +
                ", isOperator=" + isOperator +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}