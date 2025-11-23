package de.route404.busflotten.model;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Angebot;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class AngebotDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Angebot create(Angebot angebot) {
        entityManager.persist(angebot);
        return angebot;
    }

    public Angebot getById(int id) {
        return entityManager.find(Angebot.class, id);
    }

    public List<Angebot> getAll() {
        return entityManager.createQuery("SELECT a FROM Angebot a", Angebot.class).getResultList();
    }

    public Angebot update(Angebot angebot) {
        return entityManager.merge(angebot);
    }

    public boolean delete(int id) {
        Angebot angebot = entityManager.find(Angebot.class, id);
        if (angebot != null) {
            entityManager.remove(angebot);
            return true;
        }
        return false;
    }

    //  Alle Last-Minute-Angebote
    public List<Angebot> getAllLastMinute() {
        return entityManager.createQuery(
                "SELECT a FROM Angebot a WHERE a.istLastMinute = true",
                Angebot.class
        ).getResultList();
    }

    // Angebote einer bestimmten Fahrt
    public List<Angebot> getByFahrtId(int fahrtId) {
        return entityManager.createQuery(
                        "SELECT a FROM Angebot a WHERE a.fahrt.id = :fahrtId",
                        Angebot.class
                )
                .setParameter("fahrtId", fahrtId)
                .getResultList();
    }

    // Angebote nach Stadt (für Kundenregion)
    public List<Angebot> getLastMinuteForCity(String city) {
        return entityManager.createQuery(
                        "SELECT a FROM Angebot a " +
                                "JOIN a.fahrt f " +
                                "JOIN f.startHaltestelle sh " +
                                "JOIN f.zielHaltestelle zh " +
                                "WHERE a.istLastMinute = true " +
                                "AND (sh.stadt = :city OR zh.stadt = :city)",
                        Angebot.class
                )
                .setParameter("city", city)
                .getResultList();
    }
}
