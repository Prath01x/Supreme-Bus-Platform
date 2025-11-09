package de.route404.busflotten.api.dto;

public record FahrzeugDtoIn(
    String kennzeichen,
    String modell,
    Integer sitze,
    String ausstattung
) { }
