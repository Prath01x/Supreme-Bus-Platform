package de.route404.ticketshop.model.dbaccess;

import de.route404.ticketshop.model.Sitzplatzreservierung;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class SitzplatzreservierungDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Sitzplatzreservierung getById(int id) {
        return entityManager.find(Sitzplatzreservierung.class, id);
    }

    public List<Sitzplatzreservierung> getAll() {
        return entityManager.createQuery("SELECT s FROM Sitzplatzreservierung s", Sitzplatzreservierung.class)
                .getResultList();
    }

    public Sitzplatzreservierung persist(Sitzplatzreservierung res) {
        entityManager.persist(res);
        return res;
    }

    public boolean delete(int id) {
        Sitzplatzreservierung s = entityManager.find(Sitzplatzreservierung.class, id);
        if(s != null) {
            entityManager.remove(s);
            return true;
        }
        return false;
    }
}

