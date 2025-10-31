package de.route404.kundenmanagement.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;
import de.route404.kundenmanagement.model.util.PasswordTools;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

import static de.route404.kundenmanagement.model.util.PasswordTools.checkPassword;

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

    public List<Kunde> getAlleKunden() {
        return entityManager.createQuery("SELECT k FROM Kunde k", Kunde.class).getResultList();
    }

    public Kunde findKundeByNameAndPassword(String username, String password) {
        try {
            Kunde kunde = entityManager.createQuery(
                            "SELECT k FROM Kunde k WHERE k.benutzername = :username", Kunde.class)
                    .setParameter("username", username)
                    .getSingleResult();

            if (checkPassword(password, kunde.getPasswordHash(), kunde.getPasswordSalt())) {
                return kunde;
            }
        } catch (NoResultException e) {
            // Username nicht gefunden
        }
        return null; // falsches Passwort oder User nicht gefunden
    }

    public Kunde createKunde(String username, String password, String vorname, String nachname, String email, String strasse, String plz, String ort, boolean istBetreiber) {
        Kunde kunde = new Kunde();

        entityManager.getTransaction().begin();

        byte[] salt = PasswordTools.generateSalt();
        byte[] passwordHash = PasswordTools.generatePasswordHash(password, salt);

        kunde.setBenutzername(username);
        kunde.setVorname(vorname);
        kunde.setNachname(nachname);
        kunde.setEmail(email);
        kunde.setStrasse(strasse);
        kunde.setPlz(plz);
        kunde.setOrt(ort);
        kunde.setPasswordHash(passwordHash);
        kunde.setPasswordSalt(salt);
        kunde.setRegistrierungsdatum(Instant.now());
        kunde.setIsBetreiber(istBetreiber);
        System.out.println(kunde);
        entityManager.persist(kunde);
        entityManager.getTransaction().commit();
        return kunde;

    }

    public boolean deleteKunde(int kundeId) {
        Kunde kunde = entityManager.find(Kunde.class, kundeId);
        if(kunde!= null) {
            entityManager.getTransaction().begin();
            entityManager.remove(kunde);
            entityManager.flush();
            entityManager.getTransaction().commit();
            return true;
        }
        return false;
    }
}
