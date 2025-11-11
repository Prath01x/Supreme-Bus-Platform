package de.route404.busflotten.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AngebotDtoIn(
    String name,
    String beschreibung,
    BigDecimal rabattProzent,
    LocalDate gueltigBis,
    Boolean istLastMinute
) { }
