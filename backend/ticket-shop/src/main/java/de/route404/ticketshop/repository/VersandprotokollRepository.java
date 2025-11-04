package de.route404.ticketshop.repository;

import de.route404.ticketshop.model.Versandprotokoll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Versandprotokoll entity.
 * Provides CRUD operations and custom queries for shipping logs.
 */
@Repository
public interface VersandprotokollRepository extends JpaRepository<Versandprotokoll, Integer> {

    /**
     * Find all shipping logs for a specific booking.
     * @param buchungId Booking ID
     * @return List of shipping logs
     */
    List<Versandprotokoll> findByBuchungId(Integer buchungId);

    /**
     * Find a shipping log by ticket number.
     * @param ticketnummer Ticket number
     * @return Optional shipping log
     */
    Optional<Versandprotokoll> findByTicketnummer(String ticketnummer);

    /**
     * Find shipping logs sent after a specific date.
     * @param date Start date
     * @return List of shipping logs
     */
    List<Versandprotokoll> findByVersandDatumZeitAfter(LocalDateTime date);

    /**
     * Find shipping logs sent between two dates.
     * @param startDate Start date
     * @param endDate End date
     * @return List of shipping logs
     */
    List<Versandprotokoll> findByVersandDatumZeitBetween(LocalDateTime startDate, LocalDateTime endDate);
}
