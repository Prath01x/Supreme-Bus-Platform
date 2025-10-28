package de.route404.ticketshop.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity-Klasse für die Tabelle "Versandprotokoll".
 * Protokolliert den Ticketversand für eine Buchung.
 */
@Entity
@Table(name = "Versandprotokoll")
public class Versandprotokoll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buchung_id", nullable = false)
    private Buchung buchung;

    @Column(name = "ticketnummer", nullable = false, unique = true, length = 50)
    private String ticketnummer;

    @Column(name = "versand_datum_zeit", nullable = false)
    private LocalDateTime versandDatumZeit;

    @Column(name = "versand_adresse", nullable = false, columnDefinition = "TEXT")
    private String versandAdresse;

    // Constructors
    public Versandprotokoll() {
    }

    public Versandprotokoll(String ticketnummer, LocalDateTime versandDatumZeit, String versandAdresse) {
        this.ticketnummer = ticketnummer;
        this.versandDatumZeit = versandDatumZeit;
        this.versandAdresse = versandAdresse;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Buchung getBuchung() {
        return buchung;
    }

    public void setBuchung(Buchung buchung) {
        this.buchung = buchung;
    }

    public String getTicketnummer() {
        return ticketnummer;
    }

    public void setTicketnummer(String ticketnummer) {
        this.ticketnummer = ticketnummer;
    }

    public LocalDateTime getVersandDatumZeit() {
        return versandDatumZeit;
    }

    public void setVersandDatumZeit(LocalDateTime versandDatumZeit) {
        this.versandDatumZeit = versandDatumZeit;
    }

    public String getVersandAdresse() {
        return versandAdresse;
    }

    public void setVersandAdresse(String versandAdresse) {
        this.versandAdresse = versandAdresse;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Versandprotokoll{");
        sb.append("id=").append(id);
        sb.append(", ticketnummer='").append(ticketnummer).append('\'');
        sb.append(", versandDatumZeit=").append(versandDatumZeit);
        sb.append(", versandAdresse='").append(versandAdresse).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
