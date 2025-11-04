package de.route404.busflotten.model.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "fahrzeug")
public class Fahrzeug {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fahrzeug_id", nullable = false)
    private Integer id;

    @Column(name = "kennzeichen", nullable = false, length = 20)
    private String kennzeichen;

    @Column(name = "modell", nullable = false, length = 100)
    private String modell;

    @Column(name = "kapazitaet_sitze", nullable = false)
    private Integer sitze;

    @Column(name = "ausstattung", nullable = false, columnDefinition = "TEXT")
    private String ausstattung;

    // Getter
    public Integer getId()
    {
        return id;
    }

    public String getKennzeichen()
    {
        return kennzeichen;
    }

    public String getModell()
    {
        return modell;
    }

    public Integer getSitze()
    {
        return sitze;
    }

    public String getAusstattung()
    {
        return ausstattung;
    }

    // Setter
    public void setId(Integer id)
    {
        this.id = id;
    }

    public void setKennzeichen(String kennzeichen)
    {
        this.kennzeichen = kennzeichen;
    }

    public void setModell(String modell)
    {
        this.modell = modell;
    }

    public void setSitze(Integer sitze)
    {
        this.sitze = sitze;
    }

    public void setAusstattung(String ausstattung)
    {
        this.ausstattung = ausstattung;
    }


    // Ausgabe
    @Override
    public String toString()
    {
        return "Fahrzeug {ID: " + id +
                ", Kennzeichen: " + kennzeichen +
                ", Modell: " + modell +
                ", Sitze: " + sitze +
                ", Ausstattung: " + ausstattung +
                "}";
    }
}