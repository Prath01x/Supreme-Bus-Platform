package de.route404.busflotten.api.dto;

import de.route404.busflotten.model.util.Position;

public record PositionDto(
    double longitude,
    double latitude
) {
    public PositionDto(Position position) {
        this(position.getLongitude(),
            position.getLatitude());
    }
}
