package de.route404.busflotten.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.route404.busflotten.model.entities.Fahrt;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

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

    public List<Fahrt> search(Integer fahrzeugId,
            Integer startHaltestelleId, Integer zielHaltestelleId,
            LocalDateTime abfahrtsZeitVon, LocalDateTime abfahrtsZeitBis,
            LocalDateTime ankunftsZeitVon, LocalDateTime ankunftsZeitBis,
            BigDecimal grundpreisVon, BigDecimal grundpreisBis,
            Boolean istAktiv) {
        
        StringBuilder sb = new StringBuilder("SELECT f FROM Fahrt f WHERE 1=1");

        if (fahrzeugId != null) sb.append(" AND f.fahrzeug.id = :fahrzeugId");
        if (startHaltestelleId != null) sb.append(" AND f.startHaltestelle.id = :startHaltestelleId");
        if (zielHaltestelleId != null) sb.append(" AND f.zielHaltestelle.id = :zielHaltestelleId");
        if (abfahrtsZeitVon != null) sb.append(" AND f.abfahrtsZeit >= :abfahrtsZeitVon");
        if (abfahrtsZeitBis != null) sb.append(" AND f.abfahrtsZeit <= :abfahrtsZeitBis");
        if (ankunftsZeitVon != null) sb.append(" AND f.ankunftsZeit >= :ankunftsZeitVon");
        if (ankunftsZeitBis != null) sb.append(" AND f.ankunftsZeit <= :ankunftsZeitBis");
        if (grundpreisVon != null) sb.append(" AND f.grundpreis >= :grundpreisVon");
        if (grundpreisBis != null) sb.append(" AND f.grundpreis <= :grundpreisBis");
        if (istAktiv != null) sb.append(" AND f.istAktiv = :istAktiv");

        TypedQuery<Fahrt> query = entityManager.createQuery(sb.toString(), Fahrt.class);

        if (fahrzeugId != null) query.setParameter("fahrzeugId", fahrzeugId);
        if (startHaltestelleId != null) query.setParameter("startHaltestelleId", startHaltestelleId);
        if (zielHaltestelleId != null) query.setParameter("zielHaltestelleId", zielHaltestelleId);
        if (abfahrtsZeitVon != null) query.setParameter("abfahrtsZeitVon", abfahrtsZeitVon);
        if (abfahrtsZeitBis != null) query.setParameter("abfahrtsZeitBis", abfahrtsZeitBis);
        if (ankunftsZeitVon != null) query.setParameter("ankunftsZeitVon", ankunftsZeitVon);
        if (ankunftsZeitBis != null) query.setParameter("ankunftsZeitBis", ankunftsZeitBis);
        if (grundpreisVon != null) query.setParameter("grundpreisVon", grundpreisVon);
        if (grundpreisBis != null) query.setParameter("grundpreisBis", grundpreisBis);
        if (istAktiv != null) query.setParameter("istAktiv", istAktiv);

        return query.getResultList();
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
