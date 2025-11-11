package de.route404.busflotten.model;

import java.util.List;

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
}
