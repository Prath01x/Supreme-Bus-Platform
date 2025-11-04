package de.route404.ticketshop.model.dbaccess;

import de.route404.ticketshop.model.Buchungsposten;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class BuchungspostenDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Buchungsposten getById(int id) {
        return entityManager.find(Buchungsposten.class, id);
    }

    public List<Buchungsposten> getAll() {
        return entityManager.createQuery("SELECT p FROM Buchungsposten p", Buchungsposten.class).getResultList();
    }

    public Buchungsposten persist(Buchungsposten posten) {
        entityManager.persist(posten);
        return posten;
    }

    public boolean delete(int id) {
        Buchungsposten p = entityManager.find(Buchungsposten.class, id);
        if(p != null) {
            entityManager.remove(p);
            return true;
        }
        return false;
    }
}

