package de.route404.ticketshop.model;

import de.route404.ticketshop.model.enums.Buchungsstatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "buchung")
public class Buchung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer buchungId;

    private String kundenId;

    private LocalDateTime buchungsdatum;

    private BigDecimal gesamtpreis;

    @Enumerated(EnumType.STRING)
    private Buchungsstatus buchungsstatus;

    @OneToMany(mappedBy = "buchung", cascade = CascadeType.ALL)
    private List<Buchungsposten> posten = new ArrayList<>();

    // getters + setters
    public Integer getBuchungId() { return buchungId; }
    public void setBuchungId(Integer buchungId) { this.buchungId = buchungId; }

    public String getKundenId() { return kundenId; }
    public void setKundenId(String kundenId) { this.kundenId = kundenId; }

    public LocalDateTime getBuchungsdatum() { return buchungsdatum; }
    public void setBuchungsdatum(LocalDateTime buchungsdatum) { this.buchungsdatum = buchungsdatum; }

    public BigDecimal getGesamtpreis() { return gesamtpreis; }
    public void setGesamtpreis(BigDecimal gesamtpreis) { this.gesamtpreis = gesamtpreis; }

    public Buchungsstatus getBuchungsstatus() { return buchungsstatus; }
    public void setBuchungsstatus(Buchungsstatus buchungsstatus) { this.buchungsstatus = buchungsstatus; }

    public List<Buchungsposten> getPosten() { return posten; }
    public void setPosten(List<Buchungsposten> posten) { this.posten = posten; }
}

