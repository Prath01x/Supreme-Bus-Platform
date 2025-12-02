// demo-data.js
// Demo-Daten anlegen / löschen über die REST-API

// ------------------------------
// Helper
// ------------------------------
async function safeGetAll(endpoint) {
    try {
        return await api("GET", endpoint);
    } catch (err) {
        console.warn("[Seed/Clear] GET fehlgeschlagen für", endpoint, err);
        return [];
    }
}

function formatLocalDateTime(date) {
    const pad = n => String(n).padStart(2, "0");
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

function formatLocalDate(date) {
    const pad = n => String(n).padStart(2, "0");
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

// ------------------------------
// Seed: Fahrzeuge
// ------------------------------
async function seedVehicles() {
    const demoVehicles = [
        {
            kennzeichen: "KL-AB 100",
            modell: "Mercedes Sprinter",
            sitze: 20,
            ausstattung: "Klimaanlage, Navi, WLAN"
        },
        {
            kennzeichen: "KL-CD 200",
            modell: "MAN Lions Coach",
            sitze: 50,
            ausstattung: "Klimaanlage, WC, USB, WLAN"
        },
        {
            kennzeichen: "KL-EF 300",
            modell: "VW Crafter",
            sitze: 15,
            ausstattung: "Klimaanlage, Anhängerkupplung"
        }
    ];

    for (const v of demoVehicles) {
        await api("POST", "/fahrzeuge", v);
    }
}

// ------------------------------
// Seed: Haltestellen
// ------------------------------
async function seedStops() {
    const demoStops = [
        {
            name: "Kaiserslautern HS",
            stadt: "Kaiserslautern",
            positionDto: { longitude: 7.7689, latitude: 49.4478 }
        },
        {
            name: "Mannheim ZOB",
            stadt: "Mannheim",
            positionDto: { longitude: 8.4699, latitude: 49.4875 }
        },
        {
            name: "Frankfurt Hbf",
            stadt: "Frankfurt am Main",
            positionDto: { longitude: 8.6638, latitude: 50.1071 }
        }
    ];

    for (const s of demoStops) {
        await api("POST", "/haltestellen", s);
    }
}

// ------------------------------
// Seed: Fahrten (Fahrpläne)
// ------------------------------
async function seedSchedules(vehicles, stops) {
    const v1 = vehicles[0];
    const v2 = vehicles[1] || vehicles[0];

    const s1 = stops[0];
    const s2 = stops[1];
    const s3 = stops[2] || stops[1];

    const now = new Date();

    const dep1 = new Date(now.getTime());
    dep1.setDate(dep1.getDate() + 1);
    dep1.setHours(8, 0, 0, 0);
    const arr1 = new Date(dep1.getTime());
    arr1.setHours(10, 0, 0, 0);

    const dep2 = new Date(now.getTime());
    dep2.setDate(dep2.getDate() + 2);
    dep2.setHours(12, 0, 0, 0);
    const arr2 = new Date(dep2.getTime());
    arr2.setHours(14, 0, 0, 0);

    const dep3 = new Date(now.getTime());
    dep3.setHours(18, 0, 0, 0);
    const arr3 = new Date(dep3.getTime());
    arr3.setHours(21, 0, 0, 0);

    const demoSchedules = [
        {
            fahrzeugId: v1.id,
            startHaltestelleId: s1.id,
            zielHaltestelleId: s2.id,
            abfahrtsZeit: formatLocalDateTime(dep1),
            ankunftsZeit: formatLocalDateTime(arr1),
            grundpreis: 19.99,
            istAktiv: true
        },
        {
            fahrzeugId: v2.id,
            startHaltestelleId: s2.id,
            zielHaltestelleId: s3.id,
            abfahrtsZeit: formatLocalDateTime(dep2),
            ankunftsZeit: formatLocalDateTime(arr2),
            grundpreis: 24.5,
            istAktiv: true
        },
        {
            fahrzeugId: v1.id,
            startHaltestelleId: s3.id,
            zielHaltestelleId: s1.id,
            abfahrtsZeit: formatLocalDateTime(dep3),
            ankunftsZeit: formatLocalDateTime(arr3),
            grundpreis: 29.0,
            istAktiv: false
        }
    ];

    for (const f of demoSchedules) {
        await api("POST", "/fahrten", f);
    }
}

// ------------------------------
// Seed: Angebote
// ------------------------------
async function seedOffers(fahrten) {
    if (!fahrten || fahrten.length === 0) return;

    const today = new Date();
    const in14Days = new Date(today.getTime());
    in14Days.setDate(in14Days.getDate() + 14);

    const in5Days = new Date(today.getTime());
    in5Days.setDate(in5Days.getDate() + 5);

    const demoOffers = [
        {
            name: "Frühbucher 20%",
            fahrt: fahrten[0].id,
            beschreibung: "20% Rabatt für frühzeitige Buchung.",
            rabattProzent: 20,
            gueltigBis: formatLocalDate(in14Days),
            istLastMinute: false
        },
        {
            name: "Last-Minute Deal",
            fahrt: fahrten[1] ? fahrten[1].id : fahrten[0].id,
            beschreibung: "Stark reduzierter Last-Minute-Preis.",
            rabattProzent: 30,
            gueltigBis: formatLocalDate(in5Days),
            istLastMinute: true
        }
    ];

    for (const o of demoOffers) {
        await api("POST", "/angebote", o);
    }
}

// ------------------------------
// Gesamtes Seeding steuern
// ------------------------------
async function seedDemoData() {
    console.log("[Seed] Starte Demo-Daten-Check ...");

    try {
        const [vehicles, stops, schedules, offers] = await Promise.all([
            safeGetAll("/fahrzeuge/all"),
            safeGetAll("/haltestellen/all"),
            safeGetAll("/fahrten/all"),
            safeGetAll("/angebote/all")
        ]);

        let vehiclesAfter = vehicles;
        if (vehicles.length === 0) {
            console.log("[Seed] Keine Fahrzeuge -> Demo-Fahrzeuge anlegen");
            await seedVehicles();
            vehiclesAfter = await safeGetAll("/fahrzeuge/all");
        }

        let stopsAfter = stops;
        if (stops.length === 0) {
            console.log("[Seed] Keine Haltestellen -> Demo-Haltestellen anlegen");
            await seedStops();
            stopsAfter = await safeGetAll("/haltestellen/all");
        }

        let schedulesAfter = schedules;
        if (schedules.length === 0 && vehiclesAfter.length > 0 && stopsAfter.length >= 2) {
            console.log("[Seed] Keine Fahrten -> Demo-Fahrten anlegen");
            await seedSchedules(vehiclesAfter, stopsAfter);
            schedulesAfter = await safeGetAll("/fahrten/all");
        }

        if (offers.length === 0 && schedulesAfter.length > 0) {
            console.log("[Seed] Keine Angebote -> Demo-Angebote anlegen");
            await seedOffers(schedulesAfter);
        }

        console.log("[Seed] Fertig.");
    } catch (err) {
        console.error("[Seed] Fehler:", err);
    }
}

// ------------------------------
// Alle Daten löschen
// ------------------------------
async function clearDemoData() {
    const really = confirm(
        "Achtung! Es werden ALLE Fahrzeuge, Haltestellen, Fahrten und Angebote gelöscht.\n" +
        "Möchten Sie wirklich fortfahren?"
    );
    if (!really) return;

    try {
        const [angebote, fahrten, haltestellen, fahrzeuge] = await Promise.all([
            safeGetAll("/angebote/all"),
            safeGetAll("/fahrten/all"),
            safeGetAll("/haltestellen/all"),
            safeGetAll("/fahrzeuge/all")
        ]);

        for (const a of angebote) {
            await api("DELETE", `/angebote/${a.id}`);
        }
        for (const f of fahrten) {
            await api("DELETE", `/fahrten/${f.id}`);
        }
        for (const s of haltestellen) {
            await api("DELETE", `/haltestellen/${s.id}`);
        }
        for (const v of fahrzeuge) {
            await api("DELETE", `/fahrzeuge/${v.id}`);
        }

        // Listen neu laden, falls Funktionen vorhanden
        if (typeof loadVehicles === "function") await loadVehicles();
        if (typeof loadStops === "function") await loadStops();
        if (typeof loadSchedules === "function") await loadSchedules();
        if (typeof loadOffers === "function") await loadOffers();
        if (typeof loadOfferFahrten === "function") await loadOfferFahrten();

        alert("Alle Demo-Daten wurden gelöscht.");
    } catch (err) {
        console.error("[ClearDemo] Fehler beim Löschen:", err);
        alert("Fehler beim Löschen der Demo-Daten (Server nicht erreichbar?).");
    }
}

// ------------------------------
// Buttons im Header verdrahten
// ------------------------------
document.addEventListener("DOMContentLoaded", () => {
    const seedBtn = document.getElementById("seed-demo-btn");
    const clearBtn = document.getElementById("clear-demo-btn");

    if (seedBtn) {
        seedBtn.addEventListener("click", async () => {
            await seedDemoData();
            // UI aktualisieren
            if (typeof loadVehicles === "function") await loadVehicles();
            if (typeof loadStops === "function") await loadStops();
            if (typeof loadSchedules === "function") await loadSchedules();
            if (typeof loadOffers === "function") await loadOffers();
            if (typeof loadOfferFahrten === "function") await loadOfferFahrten();
            alert("Demo-Daten wurden angelegt (sofern Tabellen leer waren).");
        });
    }

    if (clearBtn) {
        clearBtn.addEventListener("click", async () => {
            await clearDemoData();
        });
    }
});