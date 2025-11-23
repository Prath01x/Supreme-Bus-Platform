// ------------------------------
// Schedule Form
// ------------------------------
const scheduleForm = document.getElementById("schedule-form");
const listContainerSchedules = document.querySelector("#add-schedule .col-right .placeholder");
let filteredSchedules = [];
let currentSchedulePage = 1;
let isSearchingSchedule = false;

scheduleForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const fahrzeugId = parseInt(document.getElementById("vehicle").value);
    const startHaltestelleId = parseInt(document.getElementById("start-stop").value);
    const zielHaltestelleId = parseInt(document.getElementById("destination-stop").value);
    const abfahrtsZeit = document.getElementById("start-time").value;
    const ankunftsZeit = document.getElementById("destination-time").value;
    const grundpreis = parseFloat(document.getElementById("base-price").value);
    const istAktiv = document.getElementById("is-active").checked;

    if (!fahrzeugId || !startHaltestelleId || !zielHaltestelleId)
        return alert("Bitte Fahrzeug und Haltestellen auswählen!");
    if (startHaltestelleId === zielHaltestelleId)
        return alert("Bitte zwei verschiedene Haltestellen auswählen!");
    if (!abfahrtsZeit || !ankunftsZeit || new Date(abfahrtsZeit) >= new Date(ankunftsZeit))
        return alert("Bitte gültige Fahrtzeiten eingeben!");
    if (isNaN(grundpreis) || grundpreis < 0)
        return alert("Bitte einen gültigen Preis eingeben!");

    const fahrtDtoIn = {
        fahrzeugId,
        startHaltestelleId,
        zielHaltestelleId,
        abfahrtsZeit,
        ankunftsZeit,
        grundpreis,
        istAktiv
    };

    try {
        const res = await fetch(`${API_BASE}/fahrten`, {
            method: "POST",
            headers: { "Accept": "application/json", "Content-Type": "application/json" },
            body: JSON.stringify(fahrtDtoIn)
        });
        if (!res.ok) return alert("Fahrt konnte nicht angelegt werden!");

        scheduleForm.reset();
        await loadSchedules();
    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Schedule Loading & Pagination
// ------------------------------
async function loadSchedules(page = 1) {
    currentSchedulePage = page;
    try {
        const res = await fetch(`${API_BASE}/fahrten/all`, { headers: { "Accept": "application/json" } });
        if (!res.ok) return listContainerSchedules.innerHTML = "Fehler beim Laden der Fahrpläne.";

        const schedules = await res.json();
        filteredSchedules = schedules;
        applySchedulePagination();
    } catch (err) {
        console.error("Fehler beim Laden der Fahrtenliste:", err);
        listContainerSchedules.innerHTML = "Server nicht erreichbar.";
    }
}

function applySchedulePagination() {
    const total = filteredSchedules.length;
    const totalPages = Math.ceil(total / pageSize);
    renderScheduleList();
    renderSchedulePagination(totalPages);
}

function renderScheduleList() {
    const start = (currentSchedulePage - 1) * pageSize;
    const end = start + pageSize;
    const items = filteredSchedules.slice(start, end);

    if (items.length === 0) return listContainerSchedules.innerHTML = "<em>Keine Fahrten gefunden.</em>";

    listContainerSchedules.innerHTML = items.map(s => {
        const abfahrtsZeitOut = new Date(s.abfahrtsZeit).toLocaleString("de-DE", { day:"2-digit", month:"2-digit", year:"numeric", hour:"2-digit", minute:"2-digit" });
        const ankunftsZeitOut = new Date(s.ankunftsZeit).toLocaleString("de-DE", { day:"2-digit", month:"2-digit", year:"numeric", hour:"2-digit", minute:"2-digit" });
        const grundpreisOut = s.grundpreis.toLocaleString("de-DE", {minimumFractionDigits: 2, maximumFractionDigits: 2});
        const istAktivOut = s.istAktiv ? "✔️" : "❌";
        return `
            <div class="schedule-entry"
                data-id="${s.id}"
                data-fahrzeug-id="${s.fahrzeugId}"
                data-start-haltestelle-id="${s.startHaltestelleId}"
                data-ziel-haltestelle-id="${s.zielHaltestelleId}"
                data-abfahrts-zeit="${s.abfahrtsZeit}"
                data-ankunfts-zeit="${s.ankunftsZeit}"
                data-grundpreis="${s.grundpreis}"
                data-ist-aktiv="${s.istAktiv}"
            >
            <div class="info-line"><span class="label">Fahrzeug:</span> <span class="value">${s.fahrzeugId}</span></div>
            <div class="info-line"><span class="label">Start-Haltestelle:</span> <span class="value">${s.startHaltestelleId}</span></div>
            <div class="info-line"><span class="label">Ziel-Haltestelle:</span> <span class="value">${s.zielHaltestelleId}</span></div>
            <div class="info-line"><span class="label">Abfahrtszeitpunkt:</span> <span class="value">${abfahrtsZeitOut}</span></div>
            <div class="info-line"><span class="label">Ankunftszeitpunkt:</span> <span class="value">${ankunftsZeitOut}</span></div>
            <div class="info-line"><span class="label">Preis:</span> <span class="value">${grundpreisOut} €</span></div>
            <div class="info-line"><span class="label">Angeboten:</span> <span class="value">${istAktivOut}</span></div>
            <div class="button-row">
                <button class="edit-schedule-btn" data-id="${s.id}">✏️ Bearbeiten</button>
                <button class="delete-schedule-btn" data-id="${s.id}">🗑️ Löschen</button>
            </div>
        </div>`;
    }).join("");

    document.querySelectorAll(".edit-schedule-btn").forEach(btn =>
        btn.addEventListener("click", e => openScheduleEditModal(e.target.dataset.id))
    );

    document.querySelectorAll(".delete-schedule-btn").forEach(btn => 
        btn.addEventListener("click", e => deleteSchedule(e.target.dataset.id))
    );
}

function renderSchedulePagination(totalPages) {
    const pagination = document.getElementById("schedule-pagination");
    if (totalPages <= 1) return pagination.innerHTML = "";

    let html = "";
    if (currentSchedulePage > 1) html += `<button onclick="changeSchedulePage(${currentSchedulePage-1})">◀</button>`;
    html += schedulePageButton(1);
    if (currentSchedulePage > 3) html += `<span class="dots">...</span>`;

    const start = Math.max(2, currentSchedulePage - 1);
    const end = Math.min(totalPages-1, currentSchedulePage + 1);
    for (let i=start;i<=end;i++) html += schedulePageButton(i);
    if (currentSchedulePage < totalPages-2) html += `<span class="dots">...</span>`;
    if (totalPages > 1) html += schedulePageButton(totalPages);
    if (currentSchedulePage < totalPages) html += `<button onclick="changeSchedulePage(${currentSchedulePage+1})">▶</button>`;
    pagination.innerHTML = html;
}

function schedulePageButton(n) {
    return `<button class="${n===currentSchedulePage?"active":""}" onclick="changeSchedulePage(${n})">${n}</button>`;
}

function changeSchedulePage(page) {
    currentSchedulePage = page;
    isSearchingSchedule ? searchSchedules(page) : loadSchedules(page);
}

// ------------------------------
// Search Funktionsalität
// ------------------------------

document.getElementById("search-schedule-btn")
    .addEventListener("click", () => {
        isSearchingSchedule = true;
        searchSchedules(1);
    });

document.getElementById("reset-schedule-btn")
    .addEventListener("click", async () => {
        isSearchingSchedule = false;

        document.getElementById("search-vehicle").value = "";
        document.getElementById("search-start-stop").value = "";
        document.getElementById("search-destination-stop").value = "";
        document.getElementById("search-start-time-from").value = "";
        document.getElementById("search-start-time-to").value = "";
        document.getElementById("search-destination-time-from").value = "";
        document.getElementById("search-destination-time-to").value = "";
        document.getElementById("search-base-price-from").value = "";
        document.getElementById("search-base-price-to").value = "";
        document.getElementById("search-is-active").checked = false;

        await loadSchedules(1);
    });


async function searchSchedules(page = 1) {
    currentPage = page;

    const fahrzeugId = parseInt(document.getElementById("search-vehicle").value);
    const startHaltestelleId = parseInt(document.getElementById("search-start-stop").value);
    const zielHaltestelleId = parseInt(document.getElementById("search-destination-stop").value);
    const abfahrtsZeitVon = document.getElementById("search-start-time-from").value;
    const abfahrtsZeitBis = document.getElementById("search-start-time-to").value;
    const ankunftsZeitVon = document.getElementById("search-destination-time-from").value;
    const ankunftsZeitBis = document.getElementById("search-destination-time-to").value;
    const grundpreisVon = parseFloat(document.getElementById("search-base-price-from").value);
    const grundpreisBis = parseFloat(document.getElementById("search-base-price-to").value);
    const istAktiv = document.getElementById("search-is-active").value; 

    const params = new URLSearchParams();

    if (!isNaN(fahrzeugId)) params.append("fahrzeugId", fahrzeugId);
    if (!isNaN(startHaltestelleId)) params.append("startHaltestelleId", startHaltestelleId);
    if (!isNaN(zielHaltestelleId)) params.append("zielHaltestelleId", zielHaltestelleId);
    if (abfahrtsZeitVon) params.append("abfahrtsZeitVon", abfahrtsZeitVon);
    if (abfahrtsZeitBis) params.append("abfahrtsZeitBis", abfahrtsZeitBis);
    if (ankunftsZeitVon) params.append("ankunftsZeitVon", ankunftsZeitVon);
    if (ankunftsZeitBis) params.append("ankunftsZeitBis", ankunftsZeitBis);
    if (!isNaN(grundpreisVon)) params.append("grundpreisVon", grundpreisVon);
    if (!isNaN(grundpreisBis)) params.append("grundpreisBis", grundpreisBis);
    if (istAktiv === "true" || istAktiv === "false") params.append("istAktiv", istAktiv);

    try {
        filteredSchedules = await api("GET", `/fahrten/search?${params.toString()}`);
        applySchedulePagination();
    } catch (err) {
        console.error("Fehler bei der Suche:", err);
        listContainerSchedules.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openScheduleEditModal(id) {
    const modal = document.getElementById("edit-schedule-modal");
    const fahrt = document.querySelector(`.schedule-entry[data-id="${id}"]`);

    // Formular füllen
    document.getElementById("edit-schedule-id").value = id;
    document.getElementById("edit-vehicle").value = fahrt.dataset.fahrzeugId;
    document.getElementById("edit-start-stop").value = fahrt.dataset.startHaltestelleId;
    document.getElementById("edit-destination-stop").value = fahrt.dataset.zielHaltestelleId;
    document.getElementById("edit-start-time").value = fahrt.dataset.abfahrtsZeit;
    document.getElementById("edit-destination-time").value = fahrt.dataset.ankunftsZeit;
    document.getElementById("edit-base-price").value = fahrt.dataset.grundpreis;
    document.getElementById("edit-is-active").checked = fahrt.dataset.istAktiv === "true";

    modal.classList.add("show");
}

// ------------------------------
// Modal schließen
// ------------------------------
document.getElementById("edit-schedule-cancel").addEventListener("click", () => {
    document.getElementById("edit-schedule-modal").classList.remove("show");
});

// ------------------------------
// Update speichern
// ------------------------------
document.getElementById("edit-schedule-form").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("edit-schedule-id").value;
    const fahrzeugId = parseInt(document.getElementById("edit-vehicle").value);
    const startHaltestelleId = parseInt(document.getElementById("edit-start-stop").value);
    const zielHaltestelleId = parseInt(document.getElementById("edit-destination-stop").value);
    const abfahrtsZeit = document.getElementById("edit-start-time").value;
    const ankunftsZeit = document.getElementById("edit-destination-time").value;
    const grundpreis = parseFloat(document.getElementById("edit-base-price").value);
    const istAktiv = document.getElementById("edit-is-active").checked;

    const updated = {
        fahrzeugId,
        startHaltestelleId,
        zielHaltestelleId,
        abfahrtsZeit,
        ankunftsZeit,
        grundpreis,
        istAktiv
    };

    try {
        const res = await fetch(`${API_BASE}/fahrten/${id}`, {
            method: "PUT",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updated)
        });

        if (!res.ok) {
            alert("Update fehlgeschlagen!");
            return;
        }

        document.getElementById("edit-schedule-modal").classList.remove("show");
        await loadSchedules(); // Liste aktualisieren

    } catch (err) {
        console.error("Fehler beim Update:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Fahrt löschen
// ------------------------------
async function deleteSchedule(id) {
    if (!confirm("Fahrt wirklich löschen?")) return;

    try {
        const res = await fetch(`${API_BASE}/fahrten/${id}`, {
            method: "DELETE"
        });

        if (res.ok) {
            console.log(`Fahrt ${id} gelöscht.`);
            await loadSchedules(); // Liste aktualisieren
        } else if (res.status === 404) {
            alert("Fahrt nicht gefunden (evtl. schon gelöscht).");
        } else {
            alert("Fehler beim Löschen der Fahrt.");
        }

    } catch (err) {
        console.error("Fehler beim Löschen:", err);
        alert("Server nicht erreichbar!");
    }
}