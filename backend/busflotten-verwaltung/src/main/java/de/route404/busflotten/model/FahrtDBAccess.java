package de.route404.busflotten.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Fahrt;
import de.route404.busflotten.model.entities.Fahrzeug;
import de.route404.busflotten.model.entities.Haltestelle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
@Transactional
public class FahrtDBAccess {
    
    @PersistenceContext
    private EntityManager entityManager;

    // DB-Getter
    public Fahrt getFahrtById(int id) {
        return entityManager.find(Fahrt.class, id);
    }

    public List<Fahrt> getAlleFahrten() {
        return entityManager.createQuery("SELECT f FROM Fahrt f", Fahrt.class).getResultList();
    }
    
    // Create
    public Fahrt createFahrt(Fahrzeug fahrzeug, Haltestelle startHaltestelle, Haltestelle zielHaltestelle, LocalDateTime abfahrtsZeit, LocalDateTime ankunftsZeit, BigDecimal grundpreis, Boolean istAktiv) {
        Fahrt fahrt = new Fahrt();

        fahrt.setFahrzeug(fahrzeug);
        fahrt.setStartHaltestelle(startHaltestelle);
        fahrt.setZielHaltestelle(zielHaltestelle);
        fahrt.setAbfahrtsZeit(abfahrtsZeit);
        fahrt.setAnkunftsZeit(ankunftsZeit);
        fahrt.setGrundpreis(grundpreis);
        fahrt.setIstAktiv(istAktiv);

        entityManager.persist(fahrt);

        return fahrt;
    }

    // Update
    public Fahrt updateFahrt(int id, Fahrzeug fahrzeug, Haltestelle startHaltestelle, Haltestelle zielHaltestelle, LocalDateTime abfahrtsZeit, LocalDateTime ankunftsZeit, BigDecimal grundpreis, Boolean istAktiv) {
        Fahrt fahrt = entityManager.find(Fahrt.class, id);

        if (fahrt == null) return null;
        if (fahrzeug != null) fahrt.setFahrzeug(fahrzeug);
        if (startHaltestelle != null) fahrt.setStartHaltestelle(startHaltestelle);
        if (zielHaltestelle != null) fahrt.setZielHaltestelle(zielHaltestelle);
        if (abfahrtsZeit != null) fahrt.setAbfahrtsZeit(abfahrtsZeit);
        if (ankunftsZeit != null) fahrt.setAnkunftsZeit(ankunftsZeit);
        if (grundpreis != null) fahrt.setGrundpreis(grundpreis);
        if (istAktiv != null) fahrt.setIstAktiv(istAktiv);

        entityManager.merge(fahrt);

        return fahrt;
    }

    // Delete
    public Boolean deleteFahrt(int fahrtId) {
        Fahrt fahrt = entityManager.find(Fahrt.class, fahrtId);
        if(fahrt != null) {
            entityManager.remove(fahrt);
            return true;
        }
        return false;
    }
}
