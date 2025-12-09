const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");

tabs.forEach(tab => {
    tab.addEventListener("click", () => {
        // Aktive Tabs zurücksetzen
        tabs.forEach(t => t.classList.remove("active"));
        contents.forEach(c => c.classList.remove("active"));

        // Geklickten Tab aktivieren
        tab.classList.add("active");
        const target = tab.getAttribute("data-tab");
        document.getElementById(target).classList.add("active");

        if (target === "bookDrive")
        {
            loadBookings();

// ===== ZUKÜNFTIGE BUCHUNGEN =====
async function loadFutureBookings() {
    try {
        const res = await fetch(`${API_BASE}/buchungen/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerFuture.innerHTML = "Fehler beim Laden der Buchungen.";
            return;
        }

        const bookings = await res.json();
        const now = new Date();

        // Filtere nur zukünftige Buchungen
        const futureBookings = bookings.filter(b => {
            const bookingDate = new Date(b.bookingDate);
            return bookingDate > now;
        });

        console.log("Zukünftige Buchungen:", futureBookings);

        if (futureBookings.length === 0) {
            listContainerFuture.innerHTML = "<em>Keine zukünftigen Buchungen vorhanden.</em>";
            return;
        }

        listContainerFuture.innerHTML = futureBookings.map(b => {
            return `
                <div class="booking-entry persisted" data-id="${b.bookingId}">
                    <div class="info-line"><span class="label">Datum:</span> <span class="value">${formatDateString(b.bookingDate)}</span></div>
                    <div class="info-line"><span class="label">Preis:</span> <span class="value">${b.totalPrice + " €"}</span></div>
                    <div class="info-line"><span class="label">Status:</span> <span class="value">${b.status}</span></div>
                    <button class="delete-drive-btn" data-id="${b.bookingId}">Stornieren</button>
                </div>
            `;
        }).join("");

        // Event Listener für Stornieren
        document.querySelectorAll("#futureBookings .delete-drive-btn").forEach(btn =>
            btn.addEventListener("click", async e => {
                await deleteBooking(e.target.dataset.id, true);
            })
        );

    } catch (err) {
        console.error("Fehler beim Laden der zukünftigen Buchungen:", err);
        listContainerFuture.innerHTML = "Server nicht erreichbar.";
    }
}

// ===== BISHERIGE BUCHUNGEN =====
async function loadPreviousBookings() {
    try {
        const res = await fetch(`${API_BASE}/buchungen/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerPrevious.innerHTML = "Fehler beim Laden der Buchungen.";
            return;
        }

        const bookings = await res.json();
        const now = new Date();

        // Filtere nur vergangene Buchungen
        const previousBookings = bookings.filter(b => {
            const bookingDate = new Date(b.bookingDate);
            return bookingDate <= now;
        });

        console.log("Bisherige Buchungen:", previousBookings);

        if (previousBookings.length === 0) {
            listContainerPrevious.innerHTML = "<em>Keine bisherigen Buchungen vorhanden.</em>";
            return;
        }

        listContainerPrevious.innerHTML = previousBookings.map(b => {
            return `
                <div class="booking-entry persisted" data-id="${b.bookingId}">
                    <div class="info-line"><span class="label">Datum:</span> <span class="value">${formatDateString(b.bookingDate)}</span></div>
                    <div class="info-line"><span class="label">Preis:</span> <span class="value">${b.totalPrice + " €"}</span></div>
                    <div class="info-line"><span class="label">Status:</span> <span class="value">${b.status}</span></div>
                </div>
            `;
        }).join("");

    } catch (err) {
        console.error("Fehler beim Laden der bisherigen Buchungen:", err);
        listContainerPrevious.innerHTML = "Server nicht erreichbar.";
    }
}
        }
        else if (target === "futureBookings")
        {
            loadFutureBookings();
        }
        else if (target === "previousBookings")
        {
            loadPreviousBookings();
        }
    });
});

const API_BASE = "http://localhost:8082/api";

const listContainerBookings = document.querySelector("#bookDrive .placeholder");
const listContainerFuture = document.querySelector("#futureBookings .placeholder");
const listContainerPrevious = document.querySelector("#previousBookings .placeholder");

// Array für temporäre Buchungen (nicht persistiert)
let temporaryBookings = [];
let tempIdCounter = 1;

const dateNow = new Date();
const dateFuture = new Date();
dateFuture.setHours(dateNow.getHours() + 1);
const datePast = new Date();
datePast.setHours(dateNow.getHours() - 1);

function createBookingsAutomated() {
    // Leere bisherige temporäre Buchungen
    temporaryBookings = [];
    tempIdCounter = 1;

    // Erstelle Beispiel-Buchungen (nur im Frontend)
    createBookingGenerator(1, dateNow);
    createBookingGenerator(1, dateFuture);
    createBookingGenerator(1, datePast);

    // Zeige die temporären Buchungen an
    displayBookings();
}

function toISOStringForAPI(date) {
    return date.toISOString();
}

document.getElementById("generatorBtn").addEventListener("click", () => {
   createBookingsAutomated();
});

function formatDateString(isoString) {
    const date = new Date(isoString);

    const day = date.getDate().toString().padStart(2, "0");
    const month = date.getMonth();
    const year = date.getFullYear();

    const hour = date.getHours().toString().padStart(2, "0");
    const minute = date.getMinutes().toString().padStart(2, "0");

    const monthNames = [
        "Januar", "Februar", "März", "April", "Mai", "Juni",
        "Juli", "August", "September", "Oktober", "November", "Dezember"
    ];

    return `${day}. ${monthNames[month]} ${year}, ${hour}:${minute} Uhr`;
}

// ===== ZUKÜNFTIGE BUCHUNGEN =====
async function loadFutureBookings() {
    try {
        const res = await fetch(`${API_BASE}/buchungen/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerFuture.innerHTML = "Fehler beim Laden der Buchungen.";
            return;
        }

        const bookings = await res.json();
        const now = new Date();

        // Filtere nur zukünftige Buchungen
        const futureBookings = bookings.filter(b => {
            const bookingDate = new Date(b.bookingDate);
            return bookingDate > now;
        });

        console.log("Zukünftige Buchungen:", futureBookings);

        if (futureBookings.length === 0) {
            listContainerFuture.innerHTML = "<em>Keine zukünftigen Buchungen vorhanden.</em>";
            return;
        }

        listContainerFuture.innerHTML = futureBookings.map(b => {
            return `
                <div class="booking-entry persisted" data-id="${b.bookingId}">
                    <div class="info-line"><span class="label">Datum:</span> <span class="value">${formatDateString(b.bookingDate)}</span></div>
                    <div class="info-line"><span class="label">Preis:</span> <span class="value">${b.totalPrice + " €"}</span></div>
                    <div class="info-line"><span class="label">Status:</span> <span class="value">${b.status}</span></div>
                    <button class="delete-drive-btn" data-id="${b.bookingId}">Stornieren</button>
                </div>
            `;
        }).join("");

        // Event Listener für Stornieren
        document.querySelectorAll("#futureBookings .delete-drive-btn").forEach(btn =>
            btn.addEventListener("click", async e => {
                await deleteBooking(e.target.dataset.id, true);
            })
        );

    } catch (err) {
        console.error("Fehler beim Laden der zukünftigen Buchungen:", err);
        listContainerFuture.innerHTML = "Server nicht erreichbar.";
    }
}

// ===== BISHERIGE BUCHUNGEN =====
async function loadPreviousBookings() {
    try {
        const res = await fetch(`${API_BASE}/buchungen/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerPrevious.innerHTML = "Fehler beim Laden der Buchungen.";
            return;
        }

        const bookings = await res.json();
        const now = new Date();

        // Filtere nur vergangene Buchungen
        const previousBookings = bookings.filter(b => {
            const bookingDate = new Date(b.bookingDate);
            return bookingDate <= now;
        });

        console.log("Bisherige Buchungen:", previousBookings);

        if (previousBookings.length === 0) {
            listContainerPrevious.innerHTML = "<em>Keine bisherigen Buchungen vorhanden.</em>";
            return;
        }

        listContainerPrevious.innerHTML = previousBookings.map(b => {
            return `
                <div class="booking-entry persisted" data-id="${b.bookingId}">
                    <div class="info-line"><span class="label">Datum:</span> <span class="value">${formatDateString(b.bookingDate)}</span></div>
                    <div class="info-line"><span class="label">Preis:</span> <span class="value">${b.totalPrice + " €"}</span></div>
                    <div class="info-line"><span class="label">Status:</span> <span class="value">${b.status}</span></div>
                </div>
            `;
        }).join("");

    } catch (err) {
        console.error("Fehler beim Laden der bisherigen Buchungen:", err);
        listContainerPrevious.innerHTML = "Server nicht erreichbar.";
    }
}

async function loadBookings() {
    try {
        const res = await fetch(`${API_BASE}/buchungen/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerBookings.innerHTML = "Fehler beim Laden der Buchungen.";
            return;
        }

        const bookings = await res.json();

        console.log(bookings);

        // Kombiniere persistierte und temporäre Buchungen
        displayBookings(bookings);

    } catch (err) {
        console.error("Fehler beim Laden der Buchungen:", err);
        listContainerBookings.innerHTML = "Server nicht erreichbar.";
    }
}

function displayBookings(persistedBookings = []) {
    // Kombiniere persistierte Buchungen aus DB und temporäre Buchungen
    const allBookings = [...persistedBookings, ...temporaryBookings];

    if (allBookings.length === 0) {
        listContainerBookings.innerHTML = "<em>Keine Buchungen vorhanden.</em>";
        return;
    }

    listContainerBookings.innerHTML = allBookings.map(b => {
        const isTemporary = b.isTemporary === true;
        const buttonLabel = isTemporary ? "Jetzt Buchen" : "Gebucht";
        const buttonClass = isTemporary ? "book-drive-btn" : "book-drive-btn disabled";

        return `
            <div class="booking-entry ${isTemporary ? 'temporary' : 'persisted'}" data-id="${b.bookingId}">
                <div class="info-line"><span class="label">Datum:</span> <span class="value">${formatDateString(b.bookingDate)}</span></div>
                <div class="info-line"><span class="label">Preis:</span> <span class="value">${b.totalPrice + " €"}</span></div>
                <div class="info-line"><span class="label">Status:</span> <span class="value">${isTemporary ? 'Entwurf' : b.status}</span></div>
                <button class="${buttonClass}" data-id="${b.bookingId}" ${isTemporary ? '' : 'disabled'}>
                    ${buttonLabel}
                </button>
                <button class="delete-drive-btn" data-id="${b.bookingId}">Löschen</button>
            </div>
        `;
    }).join("");

    // Event Listener für Löschen
    document.querySelectorAll(".delete-drive-btn").forEach(btn =>
        btn.addEventListener("click", async e => {
            const id = e.target.dataset.id;
            const booking = allBookings.find(b => b.bookingId == id);

            if (booking && booking.isTemporary) {
                // Temporäre Buchung: nur aus Array entfernen
                deleteTemporaryBooking(id);
            } else {
                // Persistierte Buchung: API-Call
                await deleteBooking(id);
            }
        })
    );

    // Event Listener für Buchen (nur für temporäre)
    document.querySelectorAll(".book-drive-btn:not(.disabled)").forEach(btn =>
        btn.addEventListener("click", async e => {
            const id = e.target.dataset.id;
            await bookDrive(id);
        })
    );
}

async function bookDrive(tempBookingId) {
    // Finde die temporäre Buchung
    const tempBooking = temporaryBookings.find(b => b.bookingId == tempBookingId);

    if (!tempBooking) {
        alert("Buchung nicht gefunden!");
        return;
    }

    console.log(`Persistiere Buchung für Kunde: ${tempBooking.customerId}`);

    try {
        const res = await fetch(`${API_BASE}/buchungen/create`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                customerId: tempBooking.customerId,
                bookingDate: toISOStringForAPI(tempBooking.bookingDate),
                totalPrice: tempBooking.totalPrice,
                status: tempBooking.status
            })
        });

        if (!res.ok) throw new Error("Erstellung der Buchung fehlgeschlagen");

        const data = await res.json();
        console.log(`Buchung ${data.bookingId} erfolgreich in DB gespeichert.`);

        // Entferne temporäre Buchung aus Array
        temporaryBookings = temporaryBookings.filter(b => b.bookingId != tempBookingId);

        // Lade Buchungen neu (zeigt jetzt die persistierte Version)
        await loadBookings();

        alert(`Buchung erfolgreich erstellt! (ID: ${data.bookingId})`);

    } catch (err) {
        console.error("Fehler beim Buchen:", err);
        alert("Fehler beim Speichern der Buchung!");
    }
}

async function deleteBooking(id, reloadFuture = false) {
    if(!confirm("Buchung wirklich löschen?")) return;

    try
    {
        const res = await fetch(`${API_BASE}/buchungen/${id}`, {
            method: "DELETE"
        });

        if (res.ok)
        {
            console.log(`Buchung ${id} gelöscht.`);

            // Lade die entsprechende Liste neu
            if (reloadFuture) {
                await loadFutureBookings();
            } else {
                await loadBookings();
            }
        } else if (res.status === 404)
        {
            alert("Buchung nicht gefunden (evtl. schon gelöscht).");
        } else
        {
            alert("Fehler beim Löschen der Buchung.");
        }
    } catch (err)
    {
        console.error("Fehler beim Löschen: ", err);
        alert("Server nicht erreichbar!");
    }
}

function deleteTemporaryBooking(id) {
    if(!confirm("Entwurf wirklich löschen?")) return;

    temporaryBookings = temporaryBookings.filter(b => b.bookingId != id);
    console.log(`Temporäre Buchung ${id} entfernt.`);
    displayBookings();
}

function createBookingGenerator(customerId, date) {
    console.log(`Erstelle temporäre Buchung für Kunde: ${customerId}`);

    // Erstelle temporäres Buchungsobjekt (nur im Frontend)
    const tempBooking = {
        bookingId: `temp_${tempIdCounter++}`,
        customerId: customerId,
        bookingDate: date,
        totalPrice: 134.35,
        status: "Confirmed",
        isTemporary: true  // Markierung für temporäre Buchung
    };

    temporaryBookings.push(tempBooking);
    console.log(`Temporäre Buchung ${tempBooking.bookingId} erstellt (nicht persistiert).`);

    return tempBooking;
}

// ===== INITIALISIERUNG =====
loadBookings();