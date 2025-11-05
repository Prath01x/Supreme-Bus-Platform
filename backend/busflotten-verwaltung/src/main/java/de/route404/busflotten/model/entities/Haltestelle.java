package de.route404.busflotten.model.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "haltestelle")
public class Haltestelle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "haltestellen_id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "stadt", nullable = false, length = 100)
    private String stadt;

    @Column(name = "lat", nullable = false, precision = 10, scale = 8)
    private BigDecimal lat;

    @Column(name = "lon", nullable = false, precision = 11, scale = 8)
    private BigDecimal lon;

    // Getter
    public Integer getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public String getStadt()
    {
        return stadt;
    }

    public BigDecimal getLat()
    {
        return lat;
    }

    public BigDecimal getLon()
    {
        return lon;
    }

    // Setter
    public void setId(Integer id)
    {
        this.id = id;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setStadt(String stadt)
    {
        this.stadt = stadt;
    }

    public void setLat(BigDecimal lat)
    {
        this.lat = lat;
    }

    public void setLon(BigDecimal lon)
    {
        this.lon = lon;
    }

    // Ausgabe
    @Override
    public String toString()
    {
        return "Haltestelle {ID: " + id +
                ", Name: " + name +
                ", Stadt: " + stadt +
                ", Latitude: " + lat +
                ", Longitude: " + lon +
                "}";
    }
}
