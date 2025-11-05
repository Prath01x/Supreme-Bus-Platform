package de.route404.ticketshop.model;

import de.route404.ticketshop.model.enums.BuchungsStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity-Klasse für die Tabelle "Buchung".
 * Repräsentiert eine Hauptbestellung eines Kunden.
 */
@Entity
@Table(name = "Buchung")
public class Buchung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "buchung_id", nullable = false)
    private Integer id;

    @Column(name = "kunden_id", nullable = false, length = 50)
    private String kundenId;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "buchungsdatum")
    private LocalDateTime buchungsdatum;

    @Column(name = "gesamtpreis", nullable = false, precision = 8, scale = 2)
    private BigDecimal gesamtpreis;

    @Enumerated(EnumType.STRING)
    @Column(name = "buchungsstatus", nullable = false)
    private BuchungsStatus buchungsstatus;

    @OneToMany(mappedBy = "buchung", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Buchungsposten> buchungsposten = new ArrayList<>();

    @OneToMany(mappedBy = "buchung", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Versandprotokoll> versandprotokolle = new ArrayList<>();

    // Constructors
    public Buchung() {
    }

    public Buchung(String kundenId, BigDecimal gesamtpreis, BuchungsStatus buchungsstatus) {
        this.kundenId = kundenId;
        this.gesamtpreis = gesamtpreis;
        this.buchungsstatus = buchungsstatus;
        this.buchungsdatum = LocalDateTime.now();
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getKundenId() {
        return kundenId;
    }

    public void setKundenId(String kundenId) {
        this.kundenId = kundenId;
    }

    public LocalDateTime getBuchungsdatum() {
        return buchungsdatum;
    }

    public void setBuchungsdatum(LocalDateTime buchungsdatum) {
        this.buchungsdatum = buchungsdatum;
    }

    public BigDecimal getGesamtpreis() {
        return gesamtpreis;
    }

    public void setGesamtpreis(BigDecimal gesamtpreis) {
        this.gesamtpreis = gesamtpreis;
    }

    public BuchungsStatus getBuchungsstatus() {
        return buchungsstatus;
    }

    public void setBuchungsstatus(BuchungsStatus buchungsstatus) {
        this.buchungsstatus = buchungsstatus;
    }

    public List<Buchungsposten> getBuchungsposten() {
        return buchungsposten;
    }

    public void setBuchungsposten(List<Buchungsposten> buchungsposten) {
        this.buchungsposten = buchungsposten;
    }

    public List<Versandprotokoll> getVersandprotokolle() {
        return versandprotokolle;
    }

    public void setVersandprotokolle(List<Versandprotokoll> versandprotokolle) {
        this.versandprotokolle = versandprotokolle;
    }

    // Helper methods for bidirectional relationships
    public void addBuchungsposten(Buchungsposten posten) {
        buchungsposten.add(posten);
        posten.setBuchung(this);
    }

    public void removeBuchungsposten(Buchungsposten posten) {
        buchungsposten.remove(posten);
        posten.setBuchung(null);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Buchung{");
        sb.append("id=").append(id);
        sb.append(", kundenId='").append(kundenId).append('\'');
        sb.append(", buchungsdatum=").append(buchungsdatum);
        sb.append(", gesamtpreis=").append(gesamtpreis);
        sb.append(", buchungsstatus=").append(buchungsstatus);
        sb.append('}');
        return sb.toString();
    }
}
