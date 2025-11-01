package de.route404.busflotten.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Fahrzeug;

import java.util.List;

@Repository
@Transactional
public class FahrzeugDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    // DB-Getter
    public Fahrzeug getFahrzeugById(int id)
    {
        return entityManager.find(Fahrzeug.class, id);
    }

    public List<Fahrzeug> getAlleFahrzeuge()
    {
        return entityManager.createQuery("SELECT f FROM Fahrzeug f", Fahrzeug.class).getResultList();
    }

    // Create
    public Fahrzeug createFahrzeug(String kennzeichen, String modell, Integer sitze, String ausstattung)
    {
        Fahrzeug fahrzeug = new Fahrzeug();

        fahrzeug.setKennzeichen(kennzeichen);
        fahrzeug.setModell(modell);
        fahrzeug.setSitze(sitze);
        fahrzeug.setAusstattung(ausstattung);

        entityManager.persist(fahrzeug);

        return fahrzeug;
    }

    // Update
    public Fahrzeug updateFahrzeug(int id, String kennzeichen, String modell, Integer sitze, String ausstattung)
    {
        Fahrzeug fahrzeug = entityManager.find(Fahrzeug.class, id);

        if (fahrzeug == null)
        {
            return null;
        }

        if (kennzeichen != null) fahrzeug.setKennzeichen(kennzeichen);
        if (modell != null) fahrzeug.setModell(modell);
        if (sitze != null) fahrzeug.setSitze(sitze);
        if (ausstattung != null) fahrzeug.setAusstattung(ausstattung);

        entityManager.merge(fahrzeug);

        return fahrzeug;
    }

    // Delete
    public boolean deleteFahrzeug(int fahrzeugId)
    {
        Fahrzeug fahrzeug = entityManager.find(Fahrzeug.class, fahrzeugId);

        if (fahrzeug != null)
        {
            entityManager.remove(fahrzeug);
            return true;
        }
        return false;
    }
}