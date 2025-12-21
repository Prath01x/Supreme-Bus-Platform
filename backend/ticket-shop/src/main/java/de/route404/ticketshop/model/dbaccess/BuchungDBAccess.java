package de.route404.ticketshop.model.dbaccess;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.enums.Buchungsstatus;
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

    public boolean existsNonCancelledBooking(String kundenId, Integer fahrtId) {
        Long cnt = entityManager.createQuery(
                        "SELECT COUNT(b) " +
                                "FROM Buchung b JOIN b.posten p " +
                                "WHERE b.kundenId = :kid " +
                                "AND p.fahrtId = :fid " +
                                "AND b.buchungsstatus <> :cancelled",
                        Long.class
                )
                .setParameter("kid", kundenId)
                .setParameter("fid", fahrtId)
                .setParameter("cancelled", Buchungsstatus.Cancelled)
                .getSingleResult();

        return cnt != null && cnt > 0;
    }

    public List<Buchung> getOpenForCompletion() {
        return entityManager.createQuery(
                        "SELECT DISTINCT b FROM Buchung b " +
                                "LEFT JOIN FETCH b.posten p " +
                                "WHERE b.buchungsstatus IN (:s1, :s2)",
                        Buchung.class
                )
                .setParameter("s1", de.route404.ticketshop.model.enums.Buchungsstatus.Confirmed)
                .setParameter("s2", de.route404.ticketshop.model.enums.Buchungsstatus.Pending)
                .getResultList();
    }

    public Buchung save(Buchung b) {
        if (b.getBuchungId() == null) {
            entityManager.persist(b);
            return b;
        }
        return entityManager.merge(b);
    }

    public List<Buchung> getAllByKundenId(String kundenId) {
        return entityManager.createQuery(
                        "SELECT DISTINCT b FROM Buchung b " +
                                "LEFT JOIN FETCH b.posten p " +
                                "WHERE b.kundenId = :kid " +
                                "ORDER BY b.buchungsdatum DESC",
                        Buchung.class
                )
                .setParameter("kid", kundenId)
                .getResultList();
    }


}
