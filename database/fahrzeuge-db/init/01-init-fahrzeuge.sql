-- Haltestelle (Stops)
CREATE TABLE haltestelle (
                             haltestellen_id INT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(100) NOT NULL,
                             stadt VARCHAR(100) NOT NULL,
                             position POINT NOT NULL
);

CREATE TABLE fahrzeug (
                          fahrzeug_id INT AUTO_INCREMENT PRIMARY KEY,
                          kennzeichen VARCHAR(20) UNIQUE NOT NULL,
                          modell VARCHAR(100),
                          kapazitaet_sitze INT NOT NULL,
                          ausstattung TEXT
);

CREATE TABLE fahrt (
                       fahrt_id INT AUTO_INCREMENT PRIMARY KEY,
                       fahrzeug_id INT NOT NULL,
                       start_haltestellen_id INT NOT NULL,
                       ziel_haltestellen_id INT NOT NULL,
                       abfahrts_zeit DATETIME NOT NULL,
                       ankunfts_zeit DATETIME NOT NULL,
                       grundpreis DECIMAL(8, 2) NOT NULL,
                       ist_aktiv BOOLEAN DEFAULT FALSE,
                       FOREIGN KEY (fahrzeug_id) REFERENCES fahrzeug(fahrzeug_id),
                       FOREIGN KEY (start_haltestellen_id) REFERENCES haltestelle(haltestellen_id),
                       FOREIGN KEY (ziel_haltestellen_id) REFERENCES haltestelle(haltestellen_id)
);

CREATE TABLE angebot (
                         angebot_id INT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         fahrt_id INT NOT NULL,
                         beschreibung TEXT,
                         rabatt_prozent DECIMAL(5, 2) NOT NULL,
                         gueltig_bis DATE,
                         ist_last_minute BOOLEAN DEFAULT FALSE,
                         FOREIGN KEY (fahrt_id) REFERENCES fahrt(fahrt_id)
);