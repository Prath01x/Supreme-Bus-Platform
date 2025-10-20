-- Schema for the 'Ticket-Shop' and 'Ticketversand' services (Bestellungen-Datenbank)

-- Buchung (Main Order)
CREATE TABLE Buchung (
                         buchung_id INT AUTO_INCREMENT PRIMARY KEY,
    -- LOGICAL FOREIGN KEY to Kunden-DB: The application logic must ensure consistency
                         kunden_id VARCHAR(50) NOT NULL,
                         buchungsdatum DATETIME DEFAULT CURRENT_TIMESTAMP,
                         gesamtpreis DECIMAL(8, 2) NOT NULL,
                         buchungsstatus ENUM('Confirmed', 'Cancelled', 'Pending') NOT NULL
);

-- Buchungsposten (Ticket Segment within an Order)
CREATE TABLE Buchungsposten (
                                posten_id INT AUTO_INCREMENT PRIMARY KEY,
                                buchung_id INT NOT NULL,
    -- LOGICAL FOREIGN KEY to Fahrzeug/Fahrten-DB: The application logic must ensure consistency
                                fahrt_id INT NOT NULL,
                                einzelpreis DECIMAL(8, 2) NOT NULL,
                                rabatt_angewandt DECIMAL(5, 2) DEFAULT 0.00,
                                FOREIGN KEY (buchung_id) REFERENCES Buchung(buchung_id)
);

-- Sitzplatzreservierung (Seat Reservation)
CREATE TABLE Sitzplatzreservierung (
                                       reservierung_id INT AUTO_INCREMENT PRIMARY KEY,
                                       buchungsposten_id INT NOT NULL,
                                       sitzplatznummer VARCHAR(10) NOT NULL,
                                       status ENUM('Reserved', 'Cancelled') NOT NULL,
                                       FOREIGN KEY (buchungsposten_id) REFERENCES Buchungsposten(posten_id),
    -- Unique constraint to prevent double-booking: A posten_id can only reserve one seat,
    -- and a sitzplatznummer for a specific fahrt_id (via buchungsposten) can only be reserved once.
    -- This key enforces the seat uniqueness:
                                       UNIQUE KEY unique_seat_per_trip (buchungsposten_id, sitzplatznummer)
);

-- Versandprotokoll (Dispatch Log)
CREATE TABLE Versandprotokoll (
                                  log_id INT AUTO_INCREMENT PRIMARY KEY,
                                  buchung_id INT NOT NULL,
                                  ticketnummer VARCHAR(50) UNIQUE NOT NULL,
                                  versand_datum_zeit DATETIME NOT NULL,
                                  versand_adresse TEXT NOT NULL,
                                  FOREIGN KEY (buchung_id) REFERENCES Buchung(buchung_id)
);