package de.route404.busflotten.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import de.route404.busflotten.model.entities.Fahrt;

public record FahrtDtoOut(
        Integer id,
        Integer fahrzeugId,
        Integer startHaltestelleId,
        Integer zielHaltestelleId,
        LocalDateTime abfahrtsZeit,
        LocalDateTime ankunftsZeit,
        BigDecimal grundpreis,
        Boolean istAktiv,
        String startHaltestelleName,
        String zielHaltestelleName
) {
    public FahrtDtoOut(Fahrt fahrt) {
        this(
                fahrt.getId(),
                fahrt.getFahrzeug().getId(),
                fahrt.getStartHaltestelle().getId(),
                fahrt.getZielHaltestelle().getId(),
                fahrt.getAbfahrtsZeit(),
                fahrt.getAnkunftsZeit(),
                fahrt.getGrundpreis(),
                fahrt.isIstAktiv(),
                fahrt.getStartHaltestelle().getName(),
                fahrt.getZielHaltestelle().getName()
        );
    }
}