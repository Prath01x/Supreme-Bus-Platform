package de.route404.ticketshop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity-Klasse für die Tabelle "Buchungsposten".
 * Repräsentiert ein einzelnes Ticket (Segment) innerhalb einer Buchung.
 */
@Entity
@Table(name = "Buchungsposten")
public class Buchungsposten {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "posten_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buchung_id", nullable = false)
    private Buchung buchung;

    @Column(name = "fahrt_id", nullable = false)
    private Integer fahrtId;

    @Column(name = "einzelpreis", nullable = false, precision = 8, scale = 2)
    private BigDecimal einzelpreis;

    @ColumnDefault("0.00")
    @Column(name = "rabatt_angewandt", precision = 5, scale = 2)
    private BigDecimal rabattAngewandt;

    @OneToMany(mappedBy = "buchungsposten", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sitzplatzreservierung> sitzplatzreservierungen = new ArrayList<>();

    // Constructors
    public Buchungsposten() {
    }

    public Buchungsposten(Integer fahrtId, BigDecimal einzelpreis) {
        this.fahrtId = fahrtId;
        this.einzelpreis = einzelpreis;
        this.rabattAngewandt = BigDecimal.ZERO;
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

    public Integer getFahrtId() {
        return fahrtId;
    }

    public void setFahrtId(Integer fahrtId) {
        this.fahrtId = fahrtId;
    }

    public BigDecimal getEinzelpreis() {
        return einzelpreis;
    }

    public void setEinzelpreis(BigDecimal einzelpreis) {
        this.einzelpreis = einzelpreis;
    }

    public BigDecimal getRabattAngewandt() {
        return rabattAngewandt;
    }

    public void setRabattAngewandt(BigDecimal rabattAngewandt) {
        this.rabattAngewandt = rabattAngewandt;
    }

    public List<Sitzplatzreservierung> getSitzplatzreservierungen() {
        return sitzplatzreservierungen;
    }

    public void setSitzplatzreservierungen(List<Sitzplatzreservierung> sitzplatzreservierungen) {
        this.sitzplatzreservierungen = sitzplatzreservierungen;
    }

    // Helper methods for bidirectional relationships
    public void addSitzplatzreservierung(Sitzplatzreservierung reservierung) {
        sitzplatzreservierungen.add(reservierung);
        reservierung.setBuchungsposten(this);
    }

    public void removeSitzplatzreservierung(Sitzplatzreservierung reservierung) {
        sitzplatzreservierungen.remove(reservierung);
        reservierung.setBuchungsposten(null);
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Buchungsposten{");
        sb.append("id=").append(id);
        sb.append(", fahrtId=").append(fahrtId);
        sb.append(", einzelpreis=").append(einzelpreis);
        sb.append(", rabattAngewandt=").append(rabattAngewandt);
        sb.append('}');
        return sb.toString();
    }
}
