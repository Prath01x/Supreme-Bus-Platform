package de.route404.ticketshop.model;

import de.route404.ticketshop.model.enums.ReservierungsStatus;
import jakarta.persistence.*;

/**
 * Entity-Klasse für die Tabelle "Sitzplatzreservierung".
 * Repräsentiert eine detaillierte Sitzplatzauswahl für einen Buchungsposten.
 */
@Entity
@Table(name = "Sitzplatzreservierung",
       uniqueConstraints = @UniqueConstraint(
           name = "unique_seat_per_trip",
           columnNames = {"buchungsposten_id", "sitzplatznummer"}
       ))
public class Sitzplatzreservierung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservierung_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buchungsposten_id", nullable = false)
    private Buchungsposten buchungsposten;

    @Column(name = "sitzplatznummer", nullable = false, length = 10)
    private String sitzplatznummer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservierungsStatus status;

    // Constructors
    public Sitzplatzreservierung() {
    }

    public Sitzplatzreservierung(String sitzplatznummer, ReservierungsStatus status) {
        this.sitzplatznummer = sitzplatznummer;
        this.status = status;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Buchungsposten getBuchungsposten() {
        return buchungsposten;
    }

    public void setBuchungsposten(Buchungsposten buchungsposten) {
        this.buchungsposten = buchungsposten;
    }

    public String getSitzplatznummer() {
        return sitzplatznummer;
    }

    public void setSitzplatznummer(String sitzplatznummer) {
        this.sitzplatznummer = sitzplatznummer;
    }

    public ReservierungsStatus getStatus() {
        return status;
    }

    public void setStatus(ReservierungsStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Sitzplatzreservierung{");
        sb.append("id=").append(id);
        sb.append(", sitzplatznummer='").append(sitzplatznummer).append('\'');
        sb.append(", status=").append(status);
        sb.append('}');
        return sb.toString();
    }
}
