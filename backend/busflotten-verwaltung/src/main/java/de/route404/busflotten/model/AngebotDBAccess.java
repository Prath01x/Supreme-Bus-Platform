package de.route404.busflotten.model;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    // DB-Getter
    public Angebot getAngebotById(int id) {
        return entityManager.find(Angebot.class, id);
    }

    public List<Angebot> getAlleAngebote() {
        return entityManager.createQuery("SELECT a FROM Angebot a", Angebot.class).getResultList();
    }
    
    // Create
    public Angebot createAngebot(String name, String beschreibung, BigDecimal rabattProzent, LocalDate gueltigBis, Boolean istLastMinute) {
        Angebot angebot = new Angebot();

        angebot.setName(name);
        angebot.setBeschreibung(beschreibung);
        angebot.setRabattProzent(rabattProzent);
        angebot.setGueltigBis(gueltigBis);
        angebot.setIstLastMinute(istLastMinute);

        entityManager.persist(angebot);

        return angebot;
    }

    // Update
    public Angebot updateAngebot(int id, String name, String beschreibung, BigDecimal rabattProzent, LocalDate gueltigBis, Boolean istLastMinute) {
        Angebot angebot = entityManager.find(Angebot.class, id);

        if (angebot == null) return null;
        if (name != null) angebot.setName(name);
        if (beschreibung != null) angebot.setBeschreibung(beschreibung);
        if (rabattProzent != null) angebot.setRabattProzent(rabattProzent);
        if (gueltigBis != null) angebot.setGueltigBis(gueltigBis);
        if (istLastMinute != null) angebot.setIstLastMinute(istLastMinute);

        entityManager.merge(angebot);

        return angebot;
    }

    // Delete
    public Boolean deleteAngebot(int angebotId) {
        Angebot angebot = entityManager.find(Angebot.class, angebotId);
        if(angebot != null) {
            entityManager.remove(angebot);
            return true;
        }
        return false;
    }
}
