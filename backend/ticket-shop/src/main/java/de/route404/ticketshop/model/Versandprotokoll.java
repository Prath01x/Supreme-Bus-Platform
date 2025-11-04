package de.route404.ticketshop.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "versandprotokoll")
public class Versandprotokoll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer logId;

    @ManyToOne
    @JoinColumn(name = "buchung_id")
    private Buchung buchung;

    private String ticketnummer;
    private LocalDateTime versandDatumZeit;

    @Lob
    private String versandAdresse;

    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }

    public Buchung getBuchung() { return buchung; }
    public void setBuchung(Buchung buchung) { this.buchung = buchung; }

    public String getTicketnummer() { return ticketnummer; }
    public void setTicketnummer(String ticketnummer) { this.ticketnummer = ticketnummer; }

    public LocalDateTime getVersandDatumZeit() { return versandDatumZeit; }
    public void setVersandDatumZeit(LocalDateTime versandDatumZeit) { this.versandDatumZeit = versandDatumZeit; }

    public String getVersandAdresse() { return versandAdresse; }
    public void setVersandAdresse(String versandAdresse) { this.versandAdresse = versandAdresse; }
}

