package de.route404.busflotten.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FahrtDtoIn(
    Integer fahrzeugId,
    Integer startHaltestelleId,
    Integer zielHaltestelleId,
    LocalDateTime abfahrtsZeit,
    LocalDateTime ankunftsZeit,
    BigDecimal grundpreis,
    Boolean istAktiv
) { }
