package de.route404.ticketshop.repository;

import de.route404.ticketshop.model.Buchungsposten;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Buchungsposten entity.
 * Provides CRUD operations and custom queries for booking items.
 */
@Repository
public interface BuchungspostenRepository extends JpaRepository<Buchungsposten, Integer> {

    /**
     * Find all booking items for a specific booking.
     * @param buchungId Booking ID
     * @return List of booking items
     */
    List<Buchungsposten> findByBuchungId(Integer buchungId);

    /**
     * Find all booking items for a specific trip (Fahrt).
     * @param fahrtId Trip ID
     * @return List of booking items
     */
    List<Buchungsposten> findByFahrtId(Integer fahrtId);
}
