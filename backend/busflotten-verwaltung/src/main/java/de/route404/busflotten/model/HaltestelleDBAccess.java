package de.route404.busflotten.model;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Haltestelle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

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
