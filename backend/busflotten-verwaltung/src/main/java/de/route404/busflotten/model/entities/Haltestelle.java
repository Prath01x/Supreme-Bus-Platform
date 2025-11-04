package de.route404.busflotten.model.entities;

import de.route404.busflotten.model.util.Position;
import de.route404.busflotten.model.util.PositionConverter;
import jakarta.persistence.*;

@Entity
@Table(name = "haltestelle")
public class Haltestelle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "haltestellen_id", nullable = false)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String stadt;

    @Convert(converter = PositionConverter.class)
    @Column(name = "position", nullable = false, columnDefinition = "POINT")
    private Position position;

    // constructors
    public Haltestelle() {}

    public Haltestelle(String name, String stadt, Position position) {
        this.name = name;
        this.stadt = stadt;
        this.position = position;
    }

    // GETTER / SETTER

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStadt() {
        return stadt;
    }

    public void setStadt(String stadt) {
        this.stadt = stadt;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    @Override
    public String toString() {
        return "Haltestelle{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", stadt='" + stadt + '\'' +
                ", position=" + position +
                '}';
    }
}
