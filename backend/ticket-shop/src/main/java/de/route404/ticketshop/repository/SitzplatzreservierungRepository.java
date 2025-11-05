package de.route404.ticketshop.repository;

import de.route404.ticketshop.model.Sitzplatzreservierung;
import de.route404.ticketshop.model.enums.ReservierungsStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Sitzplatzreservierung entity.
 * Provides CRUD operations and custom queries for seat reservations.
 */
@Repository
public interface SitzplatzreservierungRepository extends JpaRepository<Sitzplatzreservierung, Integer> {

    /**
     * Find all seat reservations for a specific booking item.
     * @param buchungspostenId Booking item ID
     * @return List of seat reservations
     */
    List<Sitzplatzreservierung> findByBuchungspostenId(Integer buchungspostenId);

    /**
     * Find seat reservations by status.
     * @param status Reservation status
     * @return List of seat reservations
     */
    List<Sitzplatzreservierung> findByStatus(ReservierungsStatus status);

    /**
     * Find a specific seat reservation by booking item and seat number.
     * @param buchungspostenId Booking item ID
     * @param sitzplatznummer Seat number
     * @return Optional seat reservation
     */
    Optional<Sitzplatzreservierung> findByBuchungspostenIdAndSitzplatznummer(
            Integer buchungspostenId, String sitzplatznummer);

    /**
     * Find all reserved seats for a specific trip (via booking item).
     * This query joins through Buchungsposten to get all reserved seats for a Fahrt.
     * @param fahrtId Trip ID
     * @param status Reservation status
     * @return List of reserved seat numbers
     */
    @Query("SELECT s FROM Sitzplatzreservierung s " +
           "JOIN s.buchungsposten bp " +
           "WHERE bp.fahrtId = :fahrtId AND s.status = :status")
    List<Sitzplatzreservierung> findReservedSeatsForFahrt(
            @Param("fahrtId") Integer fahrtId, 
            @Param("status") ReservierungsStatus status);
}
