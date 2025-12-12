package de.route404.ticketshop.api.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BuchungDtoIn(
        @NotBlank String customerId,
        @NotNull Integer angebotId
) {}


