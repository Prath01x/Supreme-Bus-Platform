package de.route404.busflotten.model.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "fahrt")
public class Fahrt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fahrt_id", nullable = false)
    private Integer id;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "fahrzeug_id", nullable = false)
    private Fahrzeug fahrzeug;

    @ManyToOne(optional = false)
    @JoinColumn(name = "start_haltestellen_id", nullable = false)
    private Haltestelle startHaltestelle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ziel_haltestellen_id", nullable = false)
    private Haltestelle zielHaltestelle;

    @Column(name = "abfahrts_zeit", nullable = false)
    private LocalDateTime abfahrtsZeit;

    @Column(name = "ankunfts_zeit", nullable = false)
    private LocalDateTime ankunftsZeit;

    @Column(name = "grundpreis", precision = 8, scale = 2, nullable = false)
    private BigDecimal grundpreis;

    @Column(name = "ist_aktiv", nullable = false)
    private Boolean istAktiv = false;


    public Integer getId() {
        return id;
    }

    public Fahrzeug getFahrzeug() {
        return fahrzeug;
    }

    public void setFahrzeug(Fahrzeug fahrzeug) {
        this.fahrzeug = fahrzeug;
    }

    public Haltestelle getStartHaltestelle() {
        return startHaltestelle;
    }

    public void setStartHaltestelle(Haltestelle startHaltestelle) {
        this.startHaltestelle = startHaltestelle;
    }

    public Haltestelle getZielHaltestelle() {
        return zielHaltestelle;
    }

    public void setZielHaltestelle(Haltestelle zielHaltestelle) {
        this.zielHaltestelle = zielHaltestelle;
    }

    public LocalDateTime getAbfahrtsZeit() {
        return abfahrtsZeit;
    }

    public void setAbfahrtsZeit(LocalDateTime abfahrtsZeit) {
        this.abfahrtsZeit = abfahrtsZeit;
    }

    public LocalDateTime getAnkunftsZeit() {
        return ankunftsZeit;
    }

    public void setAnkunftsZeit(LocalDateTime ankunftsZeit) {
        this.ankunftsZeit = ankunftsZeit;
    }

    public BigDecimal getGrundpreis() {
        return grundpreis;
    }

    public void setGrundpreis(BigDecimal grundpreis) {
        this.grundpreis = grundpreis;
    }

    public Boolean isIstAktiv() {
        return istAktiv;
    }

    public void setIstAktiv(Boolean istAktiv) {
        this.istAktiv = istAktiv;
    }

    
    @Override
    public String toString() {
        return "Fahrt [id=" + id + ", fahrzeug=" + fahrzeug + ", startHaltestelle=" + startHaltestelle
                + ", zielHaltestelle=" + zielHaltestelle + ", abfahrtsZeit=" + abfahrtsZeit + ", ankunftsZeit="
                + ankunftsZeit + ", grundpreis=" + grundpreis + ", istAktiv=" + istAktiv + "]";
    }
}
