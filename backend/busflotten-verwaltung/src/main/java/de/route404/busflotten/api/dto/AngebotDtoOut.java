package de.route404.busflotten.api.dto;

import de.route404.busflotten.model.entities.Angebot;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AngebotDtoOut(
        Integer id,
        String name,
        Integer fahrtId,
        String beschreibung,
        BigDecimal rabattProzent,
        LocalDate gueltigBis,
        Boolean istLastMinute
) {
    public AngebotDtoOut(Angebot angebot) {
        this(
                angebot.getId(),
                angebot.getName(),
                angebot.getFahrt() != null ? angebot.getFahrt().getId() : null,
                angebot.getBeschreibung(),
                angebot.getRabattProzent(),
                angebot.getGueltigBis(),
                angebot.getIstLastMinute()
        );
    }
}
