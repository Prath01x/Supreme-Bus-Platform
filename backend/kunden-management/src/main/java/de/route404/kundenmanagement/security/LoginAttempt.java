package de.route404.kundenmanagement.security;

import java.time.Instant;

/**
 * Speichert Login-Versuche für Rate Limiting.
 * Trackt fehlgeschlagene Login-Versuche pro Username.
 */
public class LoginAttempt {

    private final String username;
    private int failedAttempts;
    private Instant lastAttempt;
    private Instant lockedUntil;  // Wann ist die Sperre vorbei

    public LoginAttempt(String username) {
        this.username = username;
        this.failedAttempts = 0;
        this.lastAttempt = Instant.now();
        this.lockedUntil = null;
    }

    public String getUsername() {
        return username;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getLastAttempt() {
        return lastAttempt;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    /**
     * Registriert einen fehlgeschlagenen Login-Versuch.
     * Nach 5 Versuchen wird der Account für 15 Minuten gesperrt.
     */
    public void registerFailedAttempt() {
        this.failedAttempts++;
        this.lastAttempt = Instant.now();

        // Nach 5 Versuchen: 15 Minuten Sperre
        if (this.failedAttempts >= 5) {
            this.lockedUntil = Instant.now().plusSeconds(15 * 60);  // 15 Minuten
        }
    }

    /**
     * Setzt die fehlgeschlagenen Versuche zurück (bei erfolgreichem Login).
     */
    public void reset() {
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }

    /**
     * Prüft ob der Account aktuell gesperrt ist.
     */
    public boolean isLocked() {
        if (lockedUntil == null) {
            return false;
        }

        // Sperre vorbei?
        if (Instant.now().isAfter(lockedUntil)) {
            reset();  // Automatisch entsperren
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return "LoginAttempt{" +
                "username='" + username + '\'' +
                ", failedAttempts=" + failedAttempts +
                ", lockedUntil=" + lockedUntil +
                '}';
    }
}