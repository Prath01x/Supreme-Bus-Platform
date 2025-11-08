package de.route404.busflotten.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;

import java.math.BigDecimal;
import java.util.List;

@Repository
@Transactional
public class HaltstelleDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    // DB-Getter
    public Haltestelle getHaltestelleById(int id) {
        return entityManager.find(Haltestelle.class, id);
    }

    public List<Haltestelle> getAlleHaltestellen() {
        return entityManager.createQuery("SELECT h FROM Haltestelle h", Haltestelle.class).getResultList();
    }

    // Create
    public Haltestelle createHaltestelle(String name, String stadt, BigDecimal lat, BigDecimal lon) {

        Haltestelle haltestelle = new Haltestelle(
                name,
                stadt,
                new Position(lon.doubleValue(), lat.doubleValue())   // IMPORTANT !!!
        );

        entityManager.persist(haltestelle);
        return haltestelle;
    }

    // Update
    public Haltestelle updateHaltestelle(int id, String name, String stadt, BigDecimal lat, BigDecimal lon) {
        Haltestelle haltestelle = entityManager.find(Haltestelle.class, id);

        if (haltestelle == null) return null;

        if (name != null) haltestelle.setName(name);
        if (stadt != null) haltestelle.setStadt(stadt);

        if (lat != null && lon != null) {
            haltestelle.setPosition(new Position(lon.doubleValue(), lat.doubleValue()));
        }

        entityManager.merge(haltestelle);
        return haltestelle;
    }

    // Delete
    public boolean deleteHaltestelle(int id) {
        Haltestelle haltestelle = entityManager.find(Haltestelle.class, id);

        if (haltestelle != null) {
            entityManager.remove(haltestelle);
            return true;
        }
        return false;
    }
}
