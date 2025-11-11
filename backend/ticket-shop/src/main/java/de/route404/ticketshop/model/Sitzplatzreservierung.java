package de.route404.ticketshop.model;

import de.route404.ticketshop.model.enums.ReservierungsStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "sitzplatzreservierung",
        uniqueConstraints = @UniqueConstraint(
                name="unique_seat_per_trip",
                columnNames = {"buchungsposten_id", "sitzplatznummer"}))
public class Sitzplatzreservierung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reservierungId;

    @ManyToOne
    @JoinColumn(name = "buchungsposten_id")
    private Buchungsposten buchungsposten;

    private String sitzplatznummer;

    @Enumerated(EnumType.STRING)
    private ReservierungsStatus status;

    public Integer getReservierungId() { return reservierungId; }
    public void setReservierungId(Integer reservierungId) { this.reservierungId = reservierungId; }

    public Buchungsposten getBuchungsposten() { return buchungsposten; }
    public void setBuchungsposten(Buchungsposten buchungsposten) { this.buchungsposten = buchungsposten; }

    public String getSitzplatznummer() { return sitzplatznummer; }
    public void setSitzplatznummer(String sitzplatznummer) { this.sitzplatznummer = sitzplatznummer; }

    public ReservierungsStatus getStatus() { return status; }
    public void setStatus(ReservierungsStatus status) { this.status = status; }
}


