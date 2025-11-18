package de.route404.ticketshop.api.dto;

import java.math.BigDecimal;

public record KpiDto(
    Integer gesamtBuchungen,
    Integer fuhrparkGroesse,
    BigDecimal durchschnittlicheAuslastung
) {}
