// Tabs umschalten + Initial-Setup
const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");
const main = document.querySelector("main");

function activateTab(target) {
    tabs.forEach(t => t.classList.remove("active"));
    contents.forEach(c => c.classList.remove("active"));

    const tabEl = document.querySelector(`.tabs li[data-tab="${target}"]`);
    const contentEl = document.getElementById(target);
    if (tabEl) tabEl.classList.add("active");
    if (contentEl) contentEl.classList.add("active");

    main.classList.toggle("addVehicleWide", target === "addVehicle");
    main.classList.toggle("addScheduleWide", target === "addSchedule");
}

tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

document.addEventListener("DOMContentLoaded", () => {
    const initial = document.querySelector(".tabs li.active")?.dataset.tab
        || contents[0]?.id;
    activateTab(initial);
    loadVehicles(); // beim Laden Fahrzeugliste holen
    loadStops(); // beim Laden Haltestellenliste holen
    loadSchedules(); // beim Laden Fahrtenliste holen
});

// ------------------------------
// API-Basis
// ------------------------------
const API_BASE = "http://localhost:8083/api";

// ------------------------------
// Fahrzeug anlegen
// ------------------------------
const vehicleForm = document.getElementById("vehicle-form");
const listContainerVehicles = document.querySelector("#addVehicle .col-right .placeholder");

vehicleForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const kennzeichen = document.getElementById("licensePlate").value.trim();
    const modell = document.getElementById("model").value.trim();
    const sitze = parseInt(document.getElementById("capacity").value.trim());
    const ausstattung = document.getElementById("equipment").value.trim();

    if (!kennzeichen || !modell || !sitze) {
        alert("Bitte Kennzeichen, Modell und Kapazität eingeben!");
        return;
    }

    const fahrzeugDtoIn = {
        kennzeichen,
        modell,
        sitze,
        ausstattung
    };

    try {
        const res = await fetch(`${API_BASE}/fahrzeuge`, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(fahrzeugDtoIn)
        });

        if (!res.ok) {
            alert("Fahrzeug konnte nicht angelegt werden!");
            return;
        }

        const result = await res.json();
        console.log("Fahrzeug gespeichert:", result);

        // Formular zurücksetzen & Liste aktualisieren
        vehicleForm.reset();
        await loadVehicles();

    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Fahrzeugliste laden (mit Löschbutton)
// ------------------------------
async function loadVehicles(page = 1) {
    currentPage = page;

    try {
        const res = await fetch(`${API_BASE}/fahrzeuge/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerVehicles.innerHTML = "Fehler beim Laden der Fahrzeuge.";
            return;
        }

        const vehicles = await res.json();

        // PAGINATION BERECHNUNG
        const total = vehicles.length;
        const totalPages = Math.ceil(total / pageSize);

        const start = (page - 1) * pageSize;
        const end = start + pageSize;
        const pageVehicles = vehicles.slice(start, end);

        // VEHICLES RENDERING (wie bisher, nur pageVehicles nutzen!)
        if (pageVehicles.length === 0) {
            listContainerVehicles.innerHTML = "<em>Keine Fahrzeuge vorhanden.</em>";
        } else {
            listContainerVehicles.innerHTML = pageVehicles.map(v => {
                const emoji = v.sitze > 10 ? "🚌" : v.sitze > 2 ? "🚙" : "🚗";
                const modellText = v.modell || "unbekannt";
                const ausstattText = v.ausstattung || "-";

                return `
                    <div class="vehicle-entry" data-id="${v.id}">
                        <div class="license">${emoji} ${v.kennzeichen}</div>
                        <div class="info-line"><span class="label">Modell:</span> <span class="value">${modellText}</span></div>
                        <div class="info-line"><span class="label">Sitze:</span> <span class="value">${v.sitze}</span></div>
                        <div class="info-line"><span class="label">Ausstattung:</span> <span class="value">${ausstattText}</span></div>
                        <div class="button-row">
                            <button class="edit-vehicle-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                            <button class="delete-vehicle-btn" data-id="${v.id}">🗑️ Löschen</button>
                        </div>
                    </div>
                `;
            }).join("");

            // Event-Listener nach dem Rendern hinzufügen
            document.querySelectorAll(".delete-vehicle-btn").forEach(btn =>
                btn.addEventListener("click", async e => {
                    await deleteVehicle(e.target.dataset.id);
                })
            );

            document.querySelectorAll(".edit-vehicle-btn").forEach(btn =>
                btn.addEventListener("click", e => openVehicleEditModal(e.target.dataset.id))
            );
        }

        // Fahrzeuge in Fahrplanerstellung laden
        const vehicleSelect = document.getElementById("vehicle");
        const editVehicleSelect = document.getElementById("edit-vehicle");
        vehicleSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        editVehicleSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        vehicles.forEach(v => {
            const option = document.createElement("option");
            option.value = v.id;
            option.textContent = v.kennzeichen + " | " + v.modell;
            vehicleSelect.appendChild(option);
            editVehicleSelect.appendChild(option.cloneNode(true));
        });

        renderPagination(totalPages);

    } catch (err) {
        console.error("Fehler beim Laden der Fahrzeugliste:", err);
        listContainer.innerHTML = "Server nicht erreichbar.";
    }
}
// ------------------------------
// Pagination Rendering
// ------------------------------

let currentPage = 1;
const pageSize = 5;
let isSearching = false;

function renderPagination(totalPages) {
    const pagination = document.getElementById("pagination");

    if (totalPages <= 1) {
        pagination.innerHTML = "";
        return;
    }

    let html = "";

    // ◀ Zurück
    if (currentPage > 1) {
        html += `<button onclick="changePage(${currentPage - 1})">◀</button>`;
    }

    // Erste Seite immer anzeigen
    html += pageButton(1);

    // Ellipsis vorne
    if (currentPage > 3) {
        html += `<span class="dots">...</span>`;
    }

    // Seiten um die aktuelle Seite herum
    const start = Math.max(2, currentPage - 1);
    const end = Math.min(totalPages - 1, currentPage + 1);

    for (let i = start; i <= end; i++) {
        html += pageButton(i);
    }

    // Ellipsis hinten
    if (currentPage < totalPages - 2) {
        html += `<span class="dots">...</span>`;
    }

    // Letzte Seite immer anzeigen
    if (totalPages > 1) {
        html += pageButton(totalPages);
    }

    // Weiter ▶
    if (currentPage < totalPages) {
        html += `<button onclick="changePage(${currentPage + 1})">▶</button>`;
    }

    pagination.innerHTML = html;
}

function pageButton(pageNumber) {
    return `<button 
                class="${pageNumber === currentPage ? "active" : ""}" 
                onclick="changePage(${pageNumber})">
                ${pageNumber}
            </button>`;
}

function changePage(page) {
    currentPage = page;

    if (isSearching) {
        searchVehicles(page);
    } else {
        loadVehicles(page);
    }
}

function applyPagination() {
    const total = filteredVehicles.length;
    const totalPages = Math.ceil(total / pageSize);

    renderVehicleList();
    renderPagination(totalPages);
}

function renderVehicleList() {
    const start = (currentPage - 1) * pageSize;
    const end = start + pageSize;

    const items = filteredVehicles.slice(start, end);

    if (items.length === 0) {
        listContainerVehicles.innerHTML = "<em>Keine Fahrzeuge gefunden.</em>";
        return;
    }

    listContainerVehicles.innerHTML = items.map(v => {
        const emoji = v.sitze > 10 ? "🚌" : v.sitze > 2 ? "🚙" : "🚗";
        const modellText = v.modell || "unbekannt";
        const ausstattText = v.ausstattung || "-";

        return `
        <div class="vehicle-entry" data-id="${v.id}">
            <div class="license">${emoji} ${v.kennzeichen}</div>
            <div class="info-line"><span class="label">Modell:</span> <span class="value">${modellText}</span></div>
            <div class="info-line"><span class="label">Sitze:</span> <span class="value">${v.sitze}</span></div>
            <div class="info-line"><span class="label">Ausstattung:</span> <span class="value">${ausstattText}</span></div>
            <div class="button-row">
                <button class="edit-vehicle-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                <button class="delete-vehicle-btn" data-id="${v.id}">🗑️ Löschen</button>
            </div>
        </div>
    `;
    }).join("");

    // Event-Listener nach dem Rendern hinzufügen
    document.querySelectorAll(".delete-vehicle-btn").forEach(btn =>
        btn.addEventListener("click", async e => {
            await deleteVehicle(e.target.dataset.id);
        })
    );

    document.querySelectorAll(".edit-vehicle-btn").forEach(btn =>
        btn.addEventListener("click", e => openVehicleEditModal(e.target.dataset.id))
    );
}

// ------------------------------
// Search Funktionsalität
// ------------------------------

document.getElementById("searchBtn")
    .addEventListener("click", () => {
        isSearching = true;
        searchVehicles(1);
    });

document.getElementById("resetBtn")
    .addEventListener("click", async () => {
        isSearching = false;

        document.getElementById("searchModel").value = "";
        document.getElementById("searchPlate").value = "";
        document.getElementById("minSeats").value = "";
        document.getElementById("maxSeats").value = "";

        await loadVehicles(1);
    });


async function searchVehicles(page = 1) {
    currentPage = page;

    const modell = document.getElementById("searchModel").value.trim();
    const plate = document.getElementById("searchPlate").value.trim();
    const min = document.getElementById("minSeats").value.trim();
    const max = document.getElementById("maxSeats").value.trim();

    const params = new URLSearchParams();

    if (modell) params.append("modell", modell);
    if (plate) params.append("kennzeichen", plate);
    if (min) params.append("min", min);
    if (max) params.append("max", max);

    try {
        const res = await fetch(`${API_BASE}/fahrzeuge/search?${params.toString()}`);
        const vehicles = await res.json();

        filteredVehicles = vehicles;

        applyPagination();

        

        // Fahrzeuge in Fahrplanerstellung laden
        const vehicleSelect = document.getElementById("vehicle");
        const editVehicleSelect = document.getElementById("edit-vehicle");
        vehicleSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        editVehicleSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        vehicles.forEach(v => {
            const option = document.createElement("option");
            option.value = v.id;
            option.textContent = v.kennzeichen + " | " + v.modell;
            vehicleSelect.appendChild(option);
            editVehicleSelect.appendChild(option.cloneNode(true));
        });

    } catch (err) {
        console.error("Fehler bei der Suche:", err);
        listContainer.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openVehicleEditModal(id) {
    const modal = document.getElementById("edit-vehicle-modal");
    const fahrzeug = Array.from(document.querySelectorAll(".vehicle-entry"))
        .find(div => div.dataset.id === id);

    // Aktuelle Werte holen
    const kennzeichen = fahrzeug.querySelector(".license").textContent.split(" ").slice(1).join(" ").trim();
    const modell = fahrzeug.querySelector(".info-line:nth-child(2) .value").textContent;
    const sitze = fahrzeug.querySelector(".info-line:nth-child(3) .value").textContent;
    const ausstattung = fahrzeug.querySelector(".info-line:nth-child(4) .value").textContent;

    // Formular füllen
    document.getElementById("edit-vehicle-id").value = id;
    document.getElementById("edit-licensePlate").value = kennzeichen;
    document.getElementById("edit-model").value = modell;
    document.getElementById("edit-capacity").value = sitze;
    document.getElementById("edit-equipment").value = ausstattung;

    modal.classList.add("show");
}

// ------------------------------
// Modal schließen
// ------------------------------
document.getElementById("edit-vehicle-cancel").addEventListener("click", () => {
    document.getElementById("edit-vehicle-modal").classList.remove("show");
});

// ------------------------------
// Update speichern
// ------------------------------
document.getElementById("edit-vehicle-form").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("edit-vehicle-id").value;
    const kennzeichen = document.getElementById("edit-licensePlate").value.trim();
    const modell = document.getElementById("edit-model").value.trim();
    const sitze = parseInt(document.getElementById("edit-capacity").value);
    const ausstattung = document.getElementById("edit-equipment").value.trim();

    const updated = { kennzeichen, modell, sitze, ausstattung };

    try {
        const res = await fetch(`${API_BASE}/fahrzeuge/${id}`, {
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

        document.getElementById("edit-vehicle-modal").classList.remove("show");
        await loadVehicles(); // Liste aktualisieren

    } catch (err) {
        console.error("Fehler beim Update:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Fahrzeug löschen
// ------------------------------
async function deleteVehicle(id) {
    if (!confirm("Fahrzeug wirklich löschen?")) return;

    try {
        const res = await fetch(`${API_BASE}/fahrzeuge/${id}`, {
            method: "DELETE"
        });

        if (res.ok) {
            console.log(`Fahrzeug ${id} gelöscht.`);
            await loadVehicles(); // Liste aktualisieren
        } else if (res.status === 404) {
            alert("Fahrzeug nicht gefunden (evtl. schon gelöscht).");
        } else {
            alert("Fehler beim Löschen des Fahrzeugs.");
        }

    } catch (err) {
        console.error("Fehler beim Löschen:", err);
        alert("Server nicht erreichbar!");
    }
}


// ------------------------------
// Fahrplan anlegen
// ------------------------------
const scheduleForm = document.getElementById("schedule-form");
const listContainerSchedules = document.querySelector("#addSchedule .col-right .placeholder");

scheduleForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const fahrzeugId = parseInt(document.getElementById("vehicle").value);
    const startHaltestelleId = parseInt(document.getElementById("start-stop").value);
    const zielHaltestelleId = parseInt(document.getElementById("destination-stop").value);
    const abfahrtsZeit = document.getElementById("start-time").value;
    const ankunftsZeit = document.getElementById("destination-time").value;
    const grundpreis = parseFloat(document.getElementById("base-price").value);
    const istAktiv = document.getElementById("is-active").checked;

    if (!fahrzeugId || !startHaltestelleId || !zielHaltestelleId) {
        alert("Bitte Fahrzeug und Haltestellen auswählen!");
        return;
    }
    if (startHaltestelleId == zielHaltestelleId) {
        alert("Bitte zwei verschiedene Haltestellen auswählen!")
    }
    if (!abfahrtsZeit || !ankunftsZeit || new Date(abfahrtsZeit) >= new Date(ankunftsZeit)) {
        alert("Bitte gültige Fahrtzeiten eingeben!")
    }
    if (isNaN(grundpreis) || grundpreis < 0) {
        alert("Bitte einen gültigen Preis eingeben!");
        return;
    }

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
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(fahrtDtoIn)
        });

        if (!res.ok) {
            alert("Fahrt konnte nicht angelegt werden!");
            return;
        }

        const result = await res.json();
        console.log("Fahrt gespeichert:", result);

        // Formular zurücksetzen & Liste aktualisieren
        scheduleForm.reset();
        await loadSchedules();

    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Fahrtenliste laden (mit Löschbutton)
// ------------------------------
async function loadSchedules() {
    try {
        const res = await fetch(`${API_BASE}/fahrten/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainerSchedules.innerHTML = "Fehler beim Laden der Fahrpläne.";
            return;
        }

        const schedules = await res.json();
        console.log("Geladene Fahrpläne:", schedules);

        if (schedules.length === 0) {
            listContainerSchedules.innerHTML = "<em>Keine Fahrpläne vorhanden.</em>";
            return;
        }

        // Anzeige generieren – jetzt mit Löschbuttons
        listContainerSchedules.innerHTML = schedules.map(s => {
            const grundpreisOut = s.grundpreis.toLocaleString("de-DE", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
            const abfahrtsZeitOut = new Date(s.abfahrtsZeit).toLocaleDateString("de-DE", {
                day: "2-digit",
                month: "2-digit",
                year: "numeric",
                hour: "2-digit",
                minute: "2-digit"
            });
            const ankunftsZeitOut = new Date(s.ankunftsZeit).toLocaleDateString("de-DE", {
                day: "2-digit",
                month: "2-digit",
                year: "numeric",
                hour: "2-digit",
                minute: "2-digit"
            });
            const istAktivOut = s.istAktiv ? "✔️" : "❌";

            return `
                <div class="schedule-entry" data-id="${s.id}"
                    data-fahrzeug-id="${s.fahrzeugId}"
                    data-start-haltestelle-id="${s.startHaltestelleId}"
                    data-ziel-haltestelle-id="${s.zielHaltestelleId}"
                    data-abfahrts-zeit="${s.abfahrtsZeit}"
                    data-ankunfts-zeit="${s.ankunftsZeit}"
                    data-grundpreis="${s.grundpreis}"
                    data-ist-aktiv="${s.istAktiv}">
                    <div class="info-line"><span class="label">Fahrzeug:</span> <span class="value">${s.fahrzeugId}</span></div>
                    <div class="info-line"><span class="label">Start-Haltestelle:</span> <span class="value">${s.startHaltestelleId}</span></div>
                    <div class="info-line"><span class="label">Ziel-Haltestelle:</span> <span class="value">${s.zielHaltestelleId}</span></div>
                    <div class="info-line"><span class="label">Abfahrtszeitpunkt:</span> <span class="value">${abfahrtsZeitOut}</span></div>
                    <div class="info-line"><span class="label">Ankunftszeitpunkt:</span> <span class="value">${ankunftsZeitOut}</span></div>
                    <div class="info-line"><span class="label">Preis:</span> <span class="value">${grundpreisOut} €</span></div>
                    <div class="info-line"><span class="label">Ist Aktiv:</span> <span class="value">${istAktivOut}</span></div>
                    <div class="button-row">
                        <button class="edit-schedule-btn" data-id="${s.id}">✏️ Bearbeiten</button>
                        <button class="delete-schedule-btn" data-id="${s.id}">🗑️ Löschen</button>
                    </div>
                </div>
            `;
        }).join("");

        // Event-Listener für Buttons
        document.querySelectorAll(".delete-schedule-btn").forEach(btn =>
            btn.addEventListener("click", async e => {
                const id = e.target.dataset.id;
                await deleteSchedule(id);
            })
        );

        document.querySelectorAll(".edit-schedule-btn").forEach(btn =>
            btn.addEventListener("click", e => openScheduleEditModal(e.target.dataset.id))
        );

    } catch (err) {
        console.error("Fehler beim Laden der Fahrtplanliste:", err);
        listContainerVehicles.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Haltestellen laden
// ------------------------------
async function loadStops() {
    try {
        const res = await fetch(`${API_BASE}/haltestellen/all`, {
            headers: { "Accept": "application/json" }
        });

        const stops = await res.json();
        console.log("Geladene Haltestellen:", stops);

        // Haltestellen in Fahrplanerstellung laden
        const startStopSelect = document.getElementById("start-stop");
        const destinationStopSelect = document.getElementById("destination-stop");
        const editStartStop = document.getElementById("edit-start-stop");
        const editDestinationStop = document.getElementById("edit-destination-stop");
        startStopSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        destinationStopSelect.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        editStartStop.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        editDestinationStop.querySelectorAll('option:not([value=""])').forEach(opt => opt.remove());
        stops.forEach(s => {
            // Option für Start
            const option = document.createElement("option");
            option.value = s.id;
            option.textContent = s.name + " | " + s.stadt;
            startStopSelect.appendChild(option);
            destinationStopSelect.appendChild(option.cloneNode(true));
            editStartStop.appendChild(option.cloneNode(true));
            editDestinationStop.appendChild(option.cloneNode(true));
        });

    } catch (err) {
        console.error("Fehler beim Laden der Haltestellenliste:", err);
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