package de.route404.busflotten.model;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Fahrt;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class FahrtDBAccess {
    
    @PersistenceContext
    private EntityManager entityManager;

    public Fahrt create(Fahrt fahrt) {
        entityManager.persist(fahrt);
        return fahrt;
    }

    public Fahrt getById(int id) {
        return entityManager.find(Fahrt.class, id);
    }

    public List<Fahrt> getAll() {
        return entityManager.createQuery("SELECT f FROM Fahrt f", Fahrt.class).getResultList();
    }

    public Fahrt update(Fahrt fahrt) {
        return entityManager.merge(fahrt);
    }

    public boolean delete(int id) {
        Fahrt fahrt = entityManager.find(Fahrt.class, id);
        if(fahrt != null) {
            entityManager.remove(fahrt);
            return true;
        }
        return false;
    }
}
