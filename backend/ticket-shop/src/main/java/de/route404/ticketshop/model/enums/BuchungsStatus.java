package de.route404.ticketshop.model.enums;

/**
 * Status einer Buchung (Bestellung).
 * Entspricht dem ENUM-Typ in der Datenbank: ENUM('Confirmed', 'Cancelled', 'Pending')
 */
public enum BuchungsStatus {
    /**
     * Buchung wurde bestätigt
     */
    Confirmed,
    
    /**
     * Buchung wurde storniert
     */
    Cancelled,
    
    /**
     * Buchung ist noch ausstehend/in Bearbeitung
     */
    Pending
}
