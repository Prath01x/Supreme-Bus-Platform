package de.route404.ticketshop.model.dbaccess;

import de.route404.ticketshop.model.Buchung;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class BuchungDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Buchung getById(int id) {
        return entityManager.find(Buchung.class, id);
    }

    public List<Buchung> getAll() {
        return entityManager.createQuery("SELECT b FROM Buchung b", Buchung.class).getResultList();
    }

    public Buchung persist(Buchung buchung) {
        entityManager.persist(buchung);
        return buchung;
    }

    public boolean delete(int id) {
        Buchung b = entityManager.find(Buchung.class, id);
        if(b != null) {
            entityManager.remove(b);
            return true;
        }
        return false;
    }

    public void deleteAll() {
        entityManager
                .createQuery("DELETE FROM Buchungsposten")
                .executeUpdate();

        entityManager
                .createQuery("DELETE FROM Buchung")
                .executeUpdate();
    }
}
