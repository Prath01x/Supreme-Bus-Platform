package de.route404.busflotten.model.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "angebot")
public class Angebot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "angebot_id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "beschreibung", columnDefinition = "TEXT")
    private String beschreibung;

    @Column(name = "rabatt_prozent", precision = 5, scale = 2, nullable = false)
    private BigDecimal rabattProzent;

    @Column(name = "gueltig_bis", nullable = false)
    private LocalDate gueltigBis;

    @Column(name = "ist_last_minute", nullable = false)
    private Boolean istLastMinute = false;

    @ManyToOne
    @JoinColumn(name = "fahrt_id", nullable = false)
    private Fahrt fahrt;


    // ------------------- GETTER/SETTER -------------------

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public BigDecimal getRabattProzent() {
        return rabattProzent;
    }

    public void setRabattProzent(BigDecimal rabattProzent) {
        this.rabattProzent = rabattProzent;
    }

    public LocalDate getGueltigBis() {
        return gueltigBis;
    }

    public void setGueltigBis(LocalDate gueltigBis) {
        this.gueltigBis = gueltigBis;
    }

    public Boolean getIstLastMinute() {
        return istLastMinute;
    }

    public void setIstLastMinute(Boolean istLastMinute) {
        this.istLastMinute = istLastMinute;
    }

    public Fahrt getFahrt() {
        return fahrt;
    }

    public void setFahrt(Fahrt fahrt) {
        this.fahrt = fahrt;
    }

    @Override
    public String toString() {
        return "Angebot [id=" + id
                + ", name=" + name
                + ", beschreibung=" + beschreibung
                + ", rabattProzent=" + rabattProzent
                + ", gueltigBis=" + gueltigBis
                + ", istLastMinute=" + istLastMinute
                + ", fahrtId=" + (fahrt != null ? fahrt.getId() : "null")
                + "]";
    }
}
