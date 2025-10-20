-- Schema for the 'Kunden-Management' service (Kunden-Datenbank)

CREATE TABLE Kunde (
                       kunden_id INT AUTO_INCREMENT PRIMARY KEY,
                       benutzername VARCHAR(50) UNIQUE NOT NULL,
                       passwort_hash VARCHAR(255) NOT NULL,
                       vorname VARCHAR(100) NOT NULL,
                       nachname VARCHAR(100) NOT NULL,
                       email VARCHAR(150) UNIQUE NOT NULL,
                       strasse VARCHAR(150),
                       plz VARCHAR(10),
                       ort VARCHAR(100),
                       registrierungsdatum DATETIME DEFAULT CURRENT_TIMESTAMP,
                       is_betreiber BOOLEAN DEFAULT FALSE
);