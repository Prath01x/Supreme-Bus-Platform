package de.route404.busflotten.model;

import java.util.List;

import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Fahrzeug;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class FahrzeugDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Fahrzeug create(Fahrzeug fahrzeug) {
        entityManager.persist(fahrzeug);
        return fahrzeug;
    }

    public Fahrzeug getById(int id) {
        return entityManager.find(Fahrzeug.class, id);
    }

    public List<Fahrzeug> getAll() {
        return entityManager.createQuery("SELECT f FROM Fahrzeug f", Fahrzeug.class).getResultList();
    }

    public Fahrzeug update(Fahrzeug fahrzeug) {
        return entityManager.merge(fahrzeug);
    }

    public boolean delete(int id) {
        Fahrzeug fahrzeug = entityManager.find(Fahrzeug.class, id);
        if (fahrzeug != null) {
            entityManager.remove(fahrzeug);
            entityManager.flush();
            return true;
        }
        return false;
    }
    public List<Fahrzeug> search(String modell, String kennzeichen, Integer min, Integer max) {

        StringBuilder sb = new StringBuilder("SELECT f FROM Fahrzeug f WHERE 1=1");

        if (modell != null && !modell.isBlank()) {
            sb.append(" AND LOWER(f.modell) LIKE LOWER(:modell)");
        }
        if (kennzeichen != null && !kennzeichen.isBlank()) {
            sb.append(" AND LOWER(f.kennzeichen) LIKE LOWER(:kennzeichen)");
        }
        if (min != null) {
            sb.append(" AND f.sitze >= :min");
        }
        if (max != null) {
            sb.append(" AND f.sitze <= :max");
        }

        TypedQuery<Fahrzeug> query = entityManager
                .createQuery(sb.toString(), Fahrzeug.class);

        if (modell != null && !modell.isBlank()) {
            query.setParameter("modell", "%" + modell + "%");
        }
        if (kennzeichen != null && !kennzeichen.isBlank()) {
            query.setParameter("kennzeichen", "%" + kennzeichen + "%");
        }
        if (min != null) {
            query.setParameter("min", min);
        }
        if (max != null) {
            query.setParameter("max", max);
        }

        return query.getResultList();
    }

}
