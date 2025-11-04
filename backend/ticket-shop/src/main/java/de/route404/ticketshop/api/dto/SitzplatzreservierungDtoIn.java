package de.route404.ticketshop.api.dto;

public record SitzplatzreservierungDtoIn(
        Integer postenId,
        String seatNumber,
        String status // Reserved | Cancelled
) {}

