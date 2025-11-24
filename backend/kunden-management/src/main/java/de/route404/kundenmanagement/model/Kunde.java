package de.route404.kundenmanagement.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
public class Kunde {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kunden_id", nullable = false)
    private Integer id;

    @Column(name = "benutzername", nullable = false, length = 50)
    private String benutzername;

    @Column(name = "passwort_hash", nullable = false, length = 20)
    private byte[] passwortHash;

    @Column(name = "password_salt", nullable = false, length = 32)
    private byte[] passwordSalt;

    @Column(name = "vorname", nullable = false, length = 100)
    private String vorname;

    @Column(name = "nachname", nullable = false, length = 100)
    private String nachname;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "strasse", length = 150)
    private String strasse;

    @Column(name = "plz", length = 10)
    private String plz;

    @Column(name = "ort", length = 100)
    private String ort;

    @CreationTimestamp
    @Column(name = "registrierungsdatum")
    private Instant registrierungsdatum;

    @ColumnDefault("0")
    @Column(name = "is_betreiber")
    private Boolean isBetreiber;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public void setBenutzername(String benutzername) {
        this.benutzername = benutzername;
    }

    public byte[] getPasswordHash() {
        return passwortHash;
    }

    public void setPasswordHash(byte[] passwortHash) {
        this.passwortHash = passwortHash;
    }

    public byte[] getPasswordSalt() {
        return passwordSalt;
    }

    public void setPasswordSalt(byte[] passwordSalt) {
        this.passwordSalt = passwordSalt;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStrasse() {
        return strasse;
    }

    public void setStrasse(String strasse) {
        this.strasse = strasse;
    }

    public String getPlz() {
        return plz;
    }

    public void setPlz(String plz) {
        this.plz = plz;
    }

    public String getOrt() {
        return ort;
    }

    public void setOrt(String ort) {
        this.ort = ort;
    }

    public Instant getRegistrierungsdatum() {
        return registrierungsdatum;
    }

    public void setRegistrierungsdatum(Instant registrierungsdatum) {
        this.registrierungsdatum = registrierungsdatum;
    }

    public Boolean getIsBetreiber() {
        return isBetreiber;
    }

    public void setIsBetreiber(Boolean isBetreiber) {
        this.isBetreiber = isBetreiber;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Kunde{");
        sb.append("id=").append(id);
        sb.append(", benutzername='").append(benutzername).append('\'');
        sb.append(", passwortHash='").append(passwortHash).append('\'');
        sb.append(", passwordSalt='").append(passwordSalt).append('\'');
        sb.append(", vorname='").append(vorname).append('\'');
        sb.append(", nachname='").append(nachname).append('\'');
        sb.append(", email='").append(email).append('\'');
        sb.append(", strasse='").append(strasse).append('\'');
        sb.append(", plz='").append(plz).append('\'');
        sb.append(", ort='").append(ort).append('\'');
        sb.append(", registrierungsdatum=").append(registrierungsdatum);
        sb.append(", isBetreiber=").append(isBetreiber);
        sb.append('}');
        return sb.toString();
    }
}