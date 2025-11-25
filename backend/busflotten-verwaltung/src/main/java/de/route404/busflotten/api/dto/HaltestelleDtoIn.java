package de.route404.busflotten.api.dto;

/**
 * DTO for creating/updating Haltestellen.
 * Supports two modes:
 * 1. Direct coordinates: provide positionDto
 * 2. Address geocoding: provide adresse (will be converted to coordinates via OpenStreetMap)
 */
public record HaltestelleDtoIn(
    String name,
    String stadt,
    PositionDto positionDto,
    String adresse  // Optional: if provided, will be geocoded to coordinates
) { }
