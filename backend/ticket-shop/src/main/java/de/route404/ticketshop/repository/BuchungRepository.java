package de.route404.ticketshop.repository;

import de.route404.ticketshop.model.Buchung;
import de.route404.ticketshop.model.enums.BuchungsStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Buchung entity.
 * Provides CRUD operations and custom queries for bookings.
 */
@Repository
public interface BuchungRepository extends JpaRepository<Buchung, Integer> {

    /**
     * Find all bookings for a specific customer.
     * @param kundenId Customer ID
     * @return List of bookings
     */
    List<Buchung> findByKundenId(String kundenId);

    /**
     * Find bookings by status.
     * @param status Booking status
     * @return List of bookings with the given status
     */
    List<Buchung> findByBuchungsstatus(BuchungsStatus status);

    /**
     * Find bookings for a customer with a specific status.
     * @param kundenId Customer ID
     * @param status Booking status
     * @return List of bookings
     */
    List<Buchung> findByKundenIdAndBuchungsstatus(String kundenId, BuchungsStatus status);

    /**
     * Find bookings created after a specific date.
     * @param date Start date
     * @return List of bookings
     */
    List<Buchung> findByBuchungsdatumAfter(LocalDateTime date);

    /**
     * Find bookings created between two dates.
     * @param startDate Start date
     * @param endDate End date
     * @return List of bookings
     */
    List<Buchung> findByBuchungsdatumBetween(LocalDateTime startDate, LocalDateTime endDate);
}
