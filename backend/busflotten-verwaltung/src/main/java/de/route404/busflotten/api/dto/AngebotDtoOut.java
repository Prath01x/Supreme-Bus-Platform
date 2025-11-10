package de.route404.busflotten.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import de.route404.busflotten.model.entities.Angebot;

public record AngebotDtoOut(
    Integer id,
    String name,
    String beschreibung,
    BigDecimal rabattProzent,
    LocalDate gueltigBis,
    Boolean istLastMinute
) {
    public AngebotDtoOut(Angebot angebot) {
        this(angebot.getId(),
            angebot.getName(),
            angebot.getBeschreibung(),
            angebot.getRabattProzent(),
            angebot.getGueltigBis(),
            angebot.isIstLastMinute());
    }
}
