package de.route404.busflotten.api.dto;

public record HaltestelleDtoIn(
    String name,
    String stadt,
    PositionDto positionDto
) { }
