package de.route404.ticketshop.model.enums;

/**
 * Status einer Sitzplatzreservierung.
 * Entspricht dem ENUM-Typ in der Datenbank: ENUM('Reserved', 'Cancelled')
 */
public enum ReservierungsStatus {
    /**
     * Sitzplatz ist reserviert
     */
    Reserved,
    
    /**
     * Reservierung wurde storniert
     */
    Cancelled
}
