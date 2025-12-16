CREATE TABLE buchung (
                         buchung_id INT AUTO_INCREMENT PRIMARY KEY,
                         kunden_id VARCHAR(50) NOT NULL,
                         buchungsdatum DATETIME DEFAULT CURRENT_TIMESTAMP,
                         gesamtpreis DECIMAL(8, 2) NOT NULL,
                         buchungsstatus ENUM('Confirmed', 'Cancelled', 'Pending', 'Completed') NOT NULL
);

CREATE TABLE buchungsposten (
                                posten_id INT AUTO_INCREMENT PRIMARY KEY,
                                buchung_id INT NOT NULL,
                                fahrt_id INT NOT NULL,
                                angebot_id INT NOT NULL,
                                einzelpreis DECIMAL(8, 2) NOT NULL,
                                rabatt_angewandt DECIMAL(5, 2) DEFAULT 0.00,
                                FOREIGN KEY (buchung_id) REFERENCES Buchung(buchung_id)
);

CREATE TABLE sitzplatzreservierung (
                                       reservierung_id INT AUTO_INCREMENT PRIMARY KEY,
                                       buchungsposten_id INT NOT NULL,
                                       sitzplatznummer VARCHAR(10) NOT NULL,
                                       status ENUM('Reserved', 'Cancelled') NOT NULL,
                                       FOREIGN KEY (buchungsposten_id) REFERENCES Buchungsposten(posten_id),
                                       UNIQUE KEY unique_seat_per_trip (buchungsposten_id, sitzplatznummer)
);

CREATE TABLE versandprotokoll (
                                  log_id INT AUTO_INCREMENT PRIMARY KEY,
                                  buchung_id INT NOT NULL,
                                  ticketnummer VARCHAR(50) UNIQUE NOT NULL,
                                  versand_datum_zeit DATETIME NOT NULL,
                                  versand_adresse TEXT NOT NULL,
                                  FOREIGN KEY (buchung_id) REFERENCES Buchung(buchung_id)
);