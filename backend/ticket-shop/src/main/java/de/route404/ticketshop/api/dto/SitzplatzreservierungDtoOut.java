package de.route404.ticketshop.api.dto;

import de.route404.ticketshop.model.Sitzplatzreservierung;

public record SitzplatzreservierungDtoOut(
        Integer reservationId,
        Integer postenId,
        String seatNumber,
        String status
) {
    public SitzplatzreservierungDtoOut(Sitzplatzreservierung r) {
        this(
                r.getReservierungId(),
                r.getBuchungsposten() != null ? r.getBuchungsposten().getPostenId() : null,
                r.getSitzplatznummer(),
                r.getStatus().name()
        );
    }
}

