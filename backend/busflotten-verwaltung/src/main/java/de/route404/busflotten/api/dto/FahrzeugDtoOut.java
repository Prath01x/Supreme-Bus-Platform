package de.route404.busflotten.api.dto;

import de.route404.busflotten.model.entities.Fahrzeug;

public record FahrzeugDtoOut(
    Integer id,
    String kennzeichen,
    String modell,
    Integer sitze,
    String ausstattung
) {
    public FahrzeugDtoOut(Fahrzeug fahrzeug) {
        this(fahrzeug.getId(),
            fahrzeug.getKennzeichen(),
            fahrzeug.getModell(),
            fahrzeug.getSitze(),
            fahrzeug.getAusstattung());
    }
}
