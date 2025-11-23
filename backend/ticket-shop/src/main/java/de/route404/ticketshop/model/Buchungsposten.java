package de.route404.ticketshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buchungsposten")
public class Buchungsposten {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer postenId;

    @ManyToOne
    @JoinColumn(name = "buchung_id")
    private Buchung buchung;

    private Integer fahrtId;
    private Integer angebotId; // neu: Referenz auf das Angebot
    private BigDecimal einzelpreis;
    private BigDecimal rabattAngewandt;

    @OneToMany(mappedBy = "buchungsposten", cascade = CascadeType.ALL)
    private List<Sitzplatzreservierung> sitzplatzreservierungen = new ArrayList<>();

    public Integer getPostenId() { return postenId; }
    public void setPostenId(Integer postenId) { this.postenId = postenId; }

    public Buchung getBuchung() { return buchung; }
    public void setBuchung(Buchung buchung) { this.buchung = buchung; }

    public Integer getFahrtId() { return fahrtId; }
    public void setFahrtId(Integer fahrtId) { this.fahrtId = fahrtId; }

    public Integer getAngebotId() { return angebotId; }
    public void setAngebotId(Integer angebotId) { this.angebotId = angebotId; }

    public BigDecimal getEinzelpreis() { return einzelpreis; }
    public void setEinzelpreis(BigDecimal einzelpreis) { this.einzelpreis = einzelpreis; }

    public BigDecimal getRabattAngewandt() { return rabattAngewandt; }
    public void setRabattAngewandt(BigDecimal rabattAngewandt) { this.rabattAngewandt = rabattAngewandt; }

    public List<Sitzplatzreservierung> getSitzplatzreservierungen() { return sitzplatzreservierungen; }
    public void setSitzplatzreservierungen(List<Sitzplatzreservierung> sitzplatzreservierungen) {
        this.sitzplatzreservierungen = sitzplatzreservierungen;
    }
}
