package model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.springframework.stereotype.Service;

@Service("DBAccess")
public class KundeDBAccess {

    private static class Holder {
        private static final KundeDBAccess instance = new KundeDBAccess();

        private Holder() {
        }
    }

    public static KundeDBAccess getInstance() {
        return Holder.instance;
    }

    private static final String PERSISTENCE_UNIT_NAME = "kunden_db";
    private final EntityManager entityManager;

    public KundeDBAccess() {
        EntityManagerFactory factory =
                Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        this.entityManager = factory.createEntityManager();
    }

    public Kunde getKundeById(int id) {
        return entityManager.find(Kunde.class, id);
    }
}
