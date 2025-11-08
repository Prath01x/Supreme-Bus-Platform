package de.route404.ticketshop.api.dto;

public record VersandprotokollDtoIn(
        Integer bookingId,
        String ticketNumber,
        String shippedAddress
) {}

