// ------------------------------
// API-Basisadressen
// ------------------------------
// WICHTIG: Passe die Ports an, falls sie falsch sind
const API_TICKETSHOP = "http://localhost:8082/api";
const API_BUSFLOTTE = "http://localhost:8083/api";

// ------------------------------
// Elemente
// ------------------------------
const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");
const main = document.querySelector("main");

const messageContainer = document.getElementById("message-container");
const bookingListContainer = document.getElementById("booking-list-container");
const refreshBookingsBtn = document.getElementById("refresh-bookings");

// Test Generator Elemente
const btnTestOk = document.getElementById("run-test-ok");
const btnTestFail = document.getElementById("run-test-fail");
const logOutput = document.getElementById("log-output");

// ------------------------------
// Feedback anzeigen (Helper)
// ------------------------------
function showMessage(message, type = "ok") {
    if (messageContainer) {
        messageContainer.innerHTML = `<div class="msg ${type}">${message}</div>`;
        setTimeout(() => { messageContainer.innerHTML = ""; }, 4000);
    }
}

// Log-Funktion für den Test-Generator
function log(message, isError = false) {
    console.log(message);
    logOutput.textContent += (isError ? "❌ FEHLER: " : "✅ ") + message + "\n";
    // Auto-scroll nach unten
    logOutput.scrollTop = logOutput.scrollHeight;
}

// ------------------------------
// Tabs umschalten
// ------------------------------
function activateTab(target) {
    tabs.forEach(t => t.classList.remove("active"));
    contents.forEach(c => c.classList.remove("active"));
    const tabEl = document.querySelector(`.tabs li[data-tab="${target}"]`);
    const contentEl = document.getElementById(target);
    if (tabEl) tabEl.classList.add("active");
    if (contentEl) contentEl.classList.add("active");
}

tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

// ------------------------------
// BUCHUNGS-TAB: Buchungsliste laden
// ------------------------------
async function loadBookings() {
    if (!bookingListContainer) return;
    bookingListContainer.innerHTML = `<div class="placeholder">Lade Buchungen...</div>`;

    try {
        const res = await fetch(`${API_TICKETSHOP}/buchungen/all`, { headers: { "Accept": "application/json" } });
        if (!res.ok) throw new Error("Fehler beim Laden der Buchungen.");

        const bookings = await res.json();
        console.log("Geladene Buchungen:", bookings);
        renderBookings(bookings);

    } catch (err) {
        bookingListContainer.innerHTML = `<div class="placeholder" style="background-color: #fff1f0; color: #b91c1c;">${err.message}</div>`;
    }
}

function renderBookings(bookings) {
    if (bookings.length === 0) {
        bookingListContainer.innerHTML = `<div class="placeholder">Keine Buchungen gefunden.</div>`;
        return;
    }
    bookings.sort((a, b) => b.bookingId - a.bookingId); // Neueste zuerst

    bookingListContainer.innerHTML = bookings.map(b => {
        const isStorniert = b.status === 'Cancelled'; // Dein Schema sagt 'Cancelled'
        const preisText = b.totalPrice ? b.totalPrice.toFixed(2) : "?.??";

        return `
        <div class="booking-card" data-id="${b.bookingId}">
            <div class="booking-card-details">
                <strong>Buchung #${b.bookingId}</strong>
                Preis: ${preisText} €
                <span class="${isStorniert ? 'status-storniert' : ''}">- Status: ${b.status}</span><br>
                <small>Kunde: ${b.customerId} | Datum: ${new Date(b.bookingDate).toLocaleDateString('de-DE')}</small>
            </div>
            <button class="danger cancel-btn" data-id="${b.bookingId}" ${isStorniert ? 'disabled' : ''}>
                🗑️ Stornieren
            </button>
        </div>`;
    }).join("");
}

// ------------------------------
// BUCHUNGS-TAB: Stornieren (API-Funktion)
// ------------------------------
async function cancelBooking(id) {
    if (!confirm("Buchung wirklich stornieren?")) return;

    try {
        const res = await fetch(`${API_TICKETSHOP}/buchungen/stornieren/${id}`, { method: "PUT" });

        if (res.ok) {
            showMessage("Buchung erfolgreich storniert.", "ok");
            await loadBookings(); // Liste aktualisieren
        } else {
            // Zeigt die Server-Fehlermeldung, z.B. "Frist abgelaufen"
            throw new Error("Fehler: Buchung konnte nicht storniert werden (evtl. bereits storniert oder Frist abgelaufen?).");
        }
    } catch (err) {
        console.error("Fehler beim Stornieren:", err);
        showMessage(err.message, "error");
    }
}

// ------------------------------
// TEST-GENERATOR: API-Funktionen (Helper)
// ------------------------------

// (Schritt 1A: Haltestelle erstellen)
async function createHaltestelle(name) {
    log(`Erstelle Haltestelle: ${name}...`);
    const res = await fetch(`${API_BUSFLOTTE}/haltestellen/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: name,
            stadt: name.split(" ")[0], // Nimmt ersten Teil als Stadt
            positionDto: { longitude: 10.0, latitude: 50.0 } // Dummy-Koordinaten
        })
    });
    if (!res.ok) throw new Error("Haltestelle erstellen fehlgeschlagen.");
    const data = await res.json();
    log(`Haltestelle ${data.id} erstellt.`);
    return data; // Gibt { id: 1, ... } zurück
}

// (Schritt 1C: Fahrzeug erstellen)
async function createFahrzeug() {
    log("Erstelle Fahrzeug...");
    const res = await fetch(`${API_BUSFLOTTE}/fahrzeuge/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            kennzeichen: "B-JS-" + Math.floor(Math.random() * 999), // Zufalls-Kennzeichen
            modell: "Test-Bus",
            sitze: 50,
            ausstattung: "WLAN"
        })
    });
    if (!res.ok) throw new Error("Fahrzeug erstellen fehlgeschlagen.");
    const data = await res.json();
    log(`Fahrzeug ${data.id} erstellt.`);
    return data;
}

// (Schritt 2: Fahrt erstellen)
async function createFahrt(fahrzeugId, startId, zielId, abfahrtsZeit) {
    log(`Erstelle Fahrt (Abfahrt: ${abfahrtsZeit})...`);
    // Ankunftszeit (z.B. 2h später)
    const ankunft = new Date(abfahrtsZeit.getTime() + 2 * 60 * 60 * 1000);

    const res = await fetch(`${API_BUSFLOTTE}/fahrten/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            fahrzeugId: fahrzeugId,
            startHaltestelleId: startId,
            zielHaltestelleId: zielId,
            abfahrtsZeit: abfahrtsZeit.toISOString(), // Sendet z.B. 2025-11-20T...
            ankunftsZeit: ankunft.toISOString(),
            grundpreis: 75.50,
            istAktiv: true
        })
    });
    if (!res.ok) throw new Error("Fahrt erstellen fehlgeschlagen.");
    const data = await res.json();
    log(`Fahrt ${data.id} erstellt.`);
    return data;
}

// (Schritt 3A: Buchung erstellen)
async function createBuchung(customerId) {
    log(`Erstelle Buchung für Kunde ${customerId}...`);
    const res = await fetch(`${API_TICKETSHOP}/buchungen/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            customerId: customerId,
            totalPrice: 75.50,
            status: "Confirmed" // Pro Frma 'Confirmed'
        })
    });
    if (!res.ok) throw new Error("Buchung erstellen fehlgeschlagen.");
    const data = await res.json();
    log(`Buchung ${data.bookingId} erstellt.`);
    return data;
}

// (Schritt 3B: Buchungsposten erstellen)
async function createBuchungsposten(buchungId, fahrtId) {
    log(`Erstelle Buchungsposten (B:${buchungId}, F:${fahrtId})...`);
    const res = await fetch(`${API_TICKETSHOP}/buchungsposten/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            bookingId: buchungId,
            rideId: fahrtId,
            unitPrice: 75.50,
            discountApplied: 0.00 // WICHTIG: Zahl, nicht boolean
        })
    });
    if (!res.ok) throw new Error("Buchungsposten erstellen fehlgeschlagen.");
    const data = await res.json();
    log(`Buchungsposten ${data.id} erstellt.`);
    return data;
}

// ------------------------------
// TEST-GENERATOR: Hauptfunktion
// ------------------------------
async function runFullTest(isStornoOK) {
    logOutput.textContent = "Starte Test-Lauf...\n"; // Log zurücksetzen

    try {
        // Schritt 1: Abhängigkeiten (Haltestellen, Fahrzeug)
        const hst1 = await createHaltestelle("Test-Start " + Date.now());
        const hst2 = await createHaltestelle("Test-Ziel " + Date.now());
        const fzg = await createFahrzeug();

        // Schritt 2: Abfahrtszeit bestimmen
        const jetzt = new Date();
        let abfahrt;
        if (isStornoOK) {
            // Storno OK = Fahrt in 3 Tagen
            abfahrt = new Date(jetzt.getTime() + 3 * 24 * 60 * 60 * 1000);
        } else {
            // Storno VERBOTEN = Fahrt in 1 Stunde
            abfahrt = new Date(jetzt.getTime() + 1 * 60 * 60 * 1000);
        }

        // Schritt 3: Fahrt erstellen
        const fahrt = await createFahrt(fzg.id, hst1.id, hst2.id, abfahrt);

        // Schritt 4: Buchung + Posten erstellen
        const buchung = await createBuchung("k-WebTest-" + (isStornoOK ? "OK" : "FAIL"));
        await createBuchungsposten(buchung.bookingId, fahrt.id);

        log("\n🎉 TESTLAUF ERFOLGREICH!");
        log(`Buchung #${buchung.bookingId} für Fahrt #${fahrt.id} wurde erstellt.`);
        log("Wechsle zum 'Buchungen'-Tab und lade neu, um das Ergebnis zu sehen.");

        // Automatisch Tab wechseln
        activateTab('futureBookings');
        await loadBookings();

    } catch (error) {
        log(error.message, true);
        log("\nTestlauf ABGEBROCHEN.", true);
    }
}


// ------------------------------
// Event-Listener Initialisierung
// ------------------------------

// (Buchungs-Tab)
if (bookingListContainer) {
    bookingListContainer.addEventListener("click", async e => {
        const button = e.target.closest('.cancel-btn');
        if (button) {
            const id = button.dataset.id;
            if(id) await cancelBooking(id);
        }
    });
}
if(refreshBookingsBtn) {
    refreshBookingsBtn.addEventListener("click", loadBookings);
}

// (Test-Generator-Tab)
if (btnTestOk) {
    btnTestOk.addEventListener("click", () => runFullTest(true));
}
if (btnTestFail) {
    btnTestFail.addEventListener("click", () => runFullTest(false));
}


// --- Initialer Start ---
activateTab('futureBookings');
loadBookings();