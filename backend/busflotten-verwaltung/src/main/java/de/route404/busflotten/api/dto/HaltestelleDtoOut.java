package de.route404.busflotten.api.dto;

import de.route404.busflotten.model.entities.Haltestelle;

public record HaltestelleDtoOut(
    Integer id,
    String name,
    String stadt,
    PositionDto positionDto
) {
    public HaltestelleDtoOut(Haltestelle haltestelle) {
        this(haltestelle.getId(),
            haltestelle.getName(),
            haltestelle.getStadt(),
            new PositionDto(haltestelle.getPosition()));
    }
}
