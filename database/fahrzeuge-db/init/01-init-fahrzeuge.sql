-- Schema for the 'Busflotten- und Fahrplanverwaltung' service (Fahrzeug und Fahrten-Datenbank)

-- Haltestelle (Stops)
CREATE TABLE Haltestelle (
                             haltestellen_id INT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(100) NOT NULL,
                             stadt VARCHAR(100) NOT NULL,
                             lat DECIMAL(10, 8), -- For map display
                             lon DECIMAL(11, 8)  -- For map display
);

-- Fahrzeug (Vehicles)
CREATE TABLE Fahrzeug (
                          fahrzeug_id INT AUTO_INCREMENT PRIMARY KEY,
                          kennzeichen VARCHAR(20) UNIQUE NOT NULL,
                          modell VARCHAR(100),
                          kapazitaet_sitze INT NOT NULL,
                          ausstattung TEXT -- e.g., JSON or comma-separated list for features like WLAN, Bar
);

-- Fahrt (Trips/Schedule entries)
CREATE TABLE Fahrt (
                       fahrt_id INT AUTO_INCREMENT PRIMARY KEY,
                       fahrzeug_id INT NOT NULL,
                       start_haltestellen_id INT NOT NULL,
                       ziel_haltestellen_id INT NOT NULL,
                       abfahrts_zeit DATETIME NOT NULL,
                       ankunfts_zeit DATETIME NOT NULL,
                       grundpreis DECIMAL(8, 2) NOT NULL,
                       ist_aktiv BOOLEAN DEFAULT FALSE,
                       FOREIGN KEY (fahrzeug_id) REFERENCES Fahrzeug(fahrzeug_id),
                       FOREIGN KEY (start_haltestellen_id) REFERENCES Haltestelle(haltestellen_id),
                       FOREIGN KEY (ziel_haltestellen_id) REFERENCES Haltestelle(haltestellen_id)
);

-- Angebot (Promotions/Last-Minute)
CREATE TABLE Angebot (
                         angebot_id INT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         beschreibung TEXT,
                         rabatt_prozent DECIMAL(5, 2) NOT NULL,
                         gueltig_bis DATE,
                         ist_last_minute BOOLEAN DEFAULT FALSE
);