package de.route404.ticketshop.model.dbaccess;

import de.route404.ticketshop.model.Versandprotokoll;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class VersandprotokollDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

    public Versandprotokoll getById(int id) {
        return entityManager.find(Versandprotokoll.class, id);
    }

    public List<Versandprotokoll> getAll() {
        return entityManager.createQuery("SELECT v FROM Versandprotokoll v", Versandprotokoll.class).getResultList();
    }

    public Versandprotokoll persist(Versandprotokoll vp) {
        entityManager.persist(vp);
        return vp;
    }

    public boolean delete(int id) {
        Versandprotokoll vp = entityManager.find(Versandprotokoll.class, id);
        if(vp != null) {
            entityManager.remove(vp);
            return true;
        }
        return false;
    }
}

