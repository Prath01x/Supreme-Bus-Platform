package de.route404.kundenmanagement.model;

import de.route404.kundenmanagement.model.util.PasswordTools;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static de.route404.kundenmanagement.model.util.PasswordTools.checkPassword;

@Repository
@Transactional
public class KundeDBAccess {

    @PersistenceContext
    private EntityManager entityManager;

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
            // Benutzername nicht gefunden
        }
        return null; // falsches Passwort oder User nicht gefunden
    }

    public Kunde findKundeByNameAndPasswordAndOperator(String username, String password) {
        try {
            Kunde kunde = entityManager.createQuery(
                            "SELECT k FROM Kunde k WHERE k.benutzername = :username", Kunde.class)
                    .setParameter("username", username)
                    .getSingleResult();

            if (checkPassword(password, kunde.getPasswordHash(), kunde.getPasswordSalt()) &&
            kunde.getIsBetreiber() == true) {
                return kunde;
            }
        } catch (NoResultException e) {
            // Benutzername nicht gefunden
        }
        return null; // falsches Passwort oder User nicht gefunden oder nicht Operator
    }

    public Kunde createKunde(String username, String password, String vorname, String nachname, String email, String strasse, String plz, String ort) {
        Kunde kunde = new Kunde();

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

        entityManager.persist(kunde);

        return kunde;
    }

    public boolean deleteKunde(int kundeId) {
        Kunde kunde = entityManager.find(Kunde.class, kundeId);
        if(kunde != null) {
            entityManager.remove(kunde);
            return true;
        }
        return false;
    }
}
