package de.route404.busflotten.model;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Haltestelle;
import de.route404.busflotten.model.util.Position;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
@Transactional
public class HaltestelleDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Haltestelle create(Haltestelle haltestelle) {
        entityManager.persist(haltestelle);
        return haltestelle;
    }

    public Haltestelle getById(int id) {
        return entityManager.find(Haltestelle.class, id);
    }

    public List<Haltestelle> getAll() {
        return entityManager.createQuery("SELECT h FROM Haltestelle h", Haltestelle.class).getResultList();
    }
    
    @SuppressWarnings("unchecked")
    public List<Haltestelle> search(String name, String stadt, Position position) {

        double lonMin = 0.0;
        double lonMax = 0.0;
        double latMin = 0.0;
        double latMax = 0.0;

        StringBuilder sb = new StringBuilder("SELECT * FROM haltestelle h WHERE 1=1");

        if (name != null && !name.isBlank()) {
            sb.append(" AND LOWER(h.name) LIKE LOWER(:name)");
        }
        if (stadt != null && !stadt.isBlank()) {
            sb.append(" AND LOWER(h.stadt) LIKE LOWER(:stadt)");
        }
        if (position != null) {
            lonMin = position.getLongitude() - 0.0001;
            lonMax = position.getLongitude() + 0.0001;
            latMin = position.getLatitude() - 0.0001;
            latMax = position.getLatitude() + 0.0001;

            sb.append(" AND ST_X(h.position) BETWEEN :lonMin AND :lonMax");
            sb.append(" AND ST_Y(h.position) BETWEEN :latMin AND :latMax");
        }

        Query query = entityManager.createNativeQuery(sb.toString(), Haltestelle.class);

        if (name != null && !name.isBlank()) {
            query.setParameter("name", "%" + name + "%");
        }
        if (stadt != null && !stadt.isBlank()) {
            query.setParameter("stadt", "%" + stadt + "%");
        }
        if (position != null) {
            query.setParameter("lonMin", lonMin);
            query.setParameter("lonMax", lonMax);
            query.setParameter("latMin", latMin);
            query.setParameter("latMax", latMax);
        }

        return query.getResultList();
    }

    public Haltestelle update(Haltestelle haltestelle) {
        return entityManager.merge(haltestelle);
    }

    public boolean delete(int id) {
        Haltestelle haltestelle = entityManager.find(Haltestelle.class, id);
        if(haltestelle != null) {
            entityManager.remove(haltestelle);
            return true;
        }
        return false;
    }
}
