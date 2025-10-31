package de.route404.kundenmanagement.api.dto;

import de.route404.kundenmanagement.model.Kunde;

import java.time.Instant;

public record KundeDtoOut(
        Integer id,
        String benutzername,
        String vorname,
        String nachname,
        String email,
        String strasse,
        String plz,
        String ort,
        Instant registrierungsdatum,
        Boolean isBetreiber
) {
    public KundeDtoOut(Kunde kunde){
        this(kunde.getId(), kunde.getBenutzername(), kunde.getVorname(),
                kunde.getNachname(), kunde.getEmail(), kunde.getStrasse(), kunde.getPlz(),
                kunde.getOrt(), kunde.getRegistrierungsdatum(), kunde.getIsBetreiber());
    }
}

