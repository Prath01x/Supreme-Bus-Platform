package de.route404.kundenmanagement.security;

import java.time.Instant;

/**
 * Speichert alle wichtigen Infos über eine aktive Session.
 * Token wird bei Aktivität automatisch verlängert.
 */
public class SessionInfo {

    private final Integer kundeId;
    private final String benutzername;
    private final boolean isOperator;
    private final Instant createdAt;
    private Instant lastActivity;
    private Instant expiresAt;

    public SessionInfo(Integer kundeId, String benutzername, boolean isOperator,
                       Instant createdAt, Instant expiresAt) {
        this.kundeId = kundeId;
        this.benutzername = benutzername;
        this.isOperator = isOperator;
        this.createdAt = createdAt;
        this.lastActivity = createdAt;  // Initial = createdAt
        this.expiresAt = expiresAt;
    }

    public Integer getKundeId() {
        return kundeId;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public boolean isOperator() {
        return isOperator;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastActivity() {
        return lastActivity;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    /**
     * Aktaulisiert die letzte Aktivität und verlängert den Token.
     *
     * @param newExpiry - Neuer Ablauf-Zeitpunkt
     */
    public void refreshToken(Instant newExpiry) {
        this.lastActivity = Instant.now();
        this.expiresAt = newExpiry;
    }

    @Override
    public String toString() {
        return "SessionInfo{" +
                "kundeId=" + kundeId +
                ", benutzername='" + benutzername + '\'' +
                ", isOperator=" + isOperator +
                ", lastActivity=" + lastActivity +
                ", expiresAt=" + expiresAt +
                '}';
    }
}