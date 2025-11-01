package de.route404.kundenmanagement.api.dto;

public record KundeDtoIn(
        String benutzername,
        String passwort, // im DTO besser als Klartextfeld, Hash wird später in der Service-Schicht erstellt
        String vorname,
        String nachname,
        String email,
        String strasse,
        String plz,
        String ort,
        Boolean isBetreiber
) { }