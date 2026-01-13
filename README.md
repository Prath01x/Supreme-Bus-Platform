# Supreme Bus Travelling

## Projektübersicht

**Supreme Bus Travelling** ist eine webbasierte Plattform zur Verwaltung und Buchung von Fernbus-Fahrten. Das System verfolgt einen Microservice-Ansatz, bei dem mehrere eigenständige Services über REST-APIs miteinander kommunizieren und containerisiert mit Docker betrieben werden.

Ziel ist es, eine komfortable, sichere und moderne Alternative zur Bahn zu schaffen, mit Fokus auf Benutzerfreundlichkeit, Transparenz und Erweiterbarkeit.

---

## Vision

* Premium-Alternative zur Bahn
* Erstklassige Bus-Flotte mit modernem Service
* Einfache Online-Suche und -Buchung
* Personalisierte Sonderangebote für Kundinnen und Kunden

---

## Funktionale Anforderungen (Epics)

### Betreiber-Sicht

* Fahrzeuge über ein Web-UI anlegen und verwalten
* Fahrpläne über ein Web-UI erstellen
* Kunden auf Sonderaktionen hinweisen (kundenbezogene Platzierung auf der Startseite)
* Datenanalyse über gebuchte Fahrten zur gezielten Kundenansprache
* Wöchentliche Reports über Buchungen und Auslastung der Fahrzeuge (PDF)
* Schutz der Anwendung vor Angriffen und Datenmissbrauch

### Kunden-Sicht

* Direkte Buchung gefundener Fahrten
* Stornierung einer gebuchten Fahrt bis einen Tag vor Fahrtantritt
* Einsicht in alle bisher gebuchten Fahrten
* Suche nach "Last-Minute"-Angeboten (Fahrten am Folgetag)
* Erweiterte Detailsuche mit Zeitintervallen (z. B. zwischen Tag X und Tag Y)

---

## Systemarchitektur

Die Anwendung basiert auf einer Microservice-Architektur. Jeder Service ist unabhängig deploybar und übernimmt eine klar abgegrenzte fachliche Verantwortung.

Die Kommunikation zwischen den Services erfolgt über REST-Schnittstellen. Alle Komponenten werden in Docker-Containern betrieben und gemeinsam über Docker Compose orchestriert.

---

## Systemkomponenten

* **Kunden-Management**
  Registrierung, Authentifizierung und Verwaltung von Kundendaten

* **Ticket-Shop**
  Suche und Buchung von Fahrten

* **Ticketversand**
  Versandabwicklung sowie Logging gebuchter Tickets

* **Busflotten- und Fahrplanverwaltung**
  Administrative Verwaltung von Fahrzeugen und Fahrplänen durch Betreiber

---

## Technologie-Stack

### Frontend

* HTML, CSS, JavaScript (ohne Frameworks)
* OpenStreetMap zur Karten- und Routenanzeige

### Backend

* Spring Boot (REST-Services)
* MySQL
* Docker & Docker Compose

---

## Sicherheit

Ein umfassendes Security-Konzept (z. B. Authentifizierung, Autorisierung) wurde implementiert.

---

## Installation & Start

### Voraussetzungen

* Docker
* Docker Compose
* Docker Desktop

### Start der Anwendung

```bash
docker-compose up
```

Customerpage:
localhost:8081/customer/index.html


Operatorpage:
localhost:8081/operator/index.html

Es kann sich mit einem testuser auf der Operatorpage mit folgenden Daten angemeldet werden:
Nutzername: test1
Passwort: test

Die User können sich mit folgenden Daten anmelden:
Nutername: test[1-13]
Passwort: test

Nach dem Start sind alle Microservices containerisiert verfügbar.

---

## Projektstatus

Abgeschlossen

---

## Kontext

Dieses Projekt ist ein **Uni-Teamprojekt** und wurde im Rahmen des Moduls Teamprojekt umgesetzt.

---

## Projektteam

Teamprojekt mit **7 Mitgliedern**.

---

## Lizenz

Keine Lizenz festgelegt.