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
}

tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

document.addEventListener("DOMContentLoaded", () => {
    const initial = document.querySelector(".tabs li.active")?.dataset.tab
        || contents[0]?.id;
    activateTab(initial);
    loadVehicles(); // beim Laden gleich Fahrzeugliste holen
});

// ------------------------------
// API-Basis
// ------------------------------
const API_BASE = "http://localhost:8083/api/fahrzeuge";

// ------------------------------
// Fahrzeug anlegen
// ------------------------------
const vehicleForm = document.getElementById("vehicle-form");
const listContainer = document.querySelector("#addVehicle .col-right .placeholder");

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
        const res = await fetch(`${API_BASE}/create`, {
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
        const res = await fetch(`${API_BASE}/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainer.innerHTML = "Fehler beim Laden der Fahrzeuge.";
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
            listContainer.innerHTML = "<em>Keine Fahrzeuge vorhanden.</em>";
        } else {
            listContainer.innerHTML = pageVehicles.map(v => {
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
                            <button class="edit-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                            <button class="delete-btn" data-id="${v.id}">🗑️ Löschen</button>
                        </div>
                    </div>
                `;
            }).join("");
        }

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
        listContainer.innerHTML = "<em>Keine Fahrzeuge gefunden.</em>";
        return;
    }

    listContainer.innerHTML = items.map(v => {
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
                <button class="edit-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                <button class="delete-btn" data-id="${v.id}">🗑️ Löschen</button>
            </div>
        </div>
    `;
    }).join("");

    // Event-Listener nach dem Rendern hinzufügen
    document.querySelectorAll(".delete-btn").forEach(btn =>
        btn.addEventListener("click", async e => {
            await deleteVehicle(e.target.dataset.id);
        })
    );

    document.querySelectorAll(".edit-btn").forEach(btn =>
        btn.addEventListener("click", e => openEditModal(e.target.dataset.id))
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
        const res = await fetch(`${API_BASE}/search?${params.toString()}`);
        const vehicles = await res.json();

        allVehicles = vehicles;
        filteredVehicles = vehicles;

        applyPagination();

    } catch (err) {
        console.error("Fehler bei der Suche:", err);
        listContainer.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openEditModal(id) {
    const modal = document.getElementById("editModal");
    const fahrzeug = Array.from(document.querySelectorAll(".vehicle-entry"))
        .find(div => div.dataset.id === id);

    // Aktuelle Werte holen
    const kennzeichen = fahrzeug.querySelector(".license").textContent.split(" ").slice(1).join(" ").trim();
    const modell = fahrzeug.querySelector(".info-line:nth-child(2) .value").textContent;
    const sitze = fahrzeug.querySelector(".info-line:nth-child(3) .value").textContent;
    const ausstattung = fahrzeug.querySelector(".info-line:nth-child(4) .value").textContent;

    // Formular füllen
    document.getElementById("edit-id").value = id;
    document.getElementById("edit-licensePlate").value = kennzeichen;
    document.getElementById("edit-model").value = modell;
    document.getElementById("edit-capacity").value = sitze;
    document.getElementById("edit-equipment").value = ausstattung;

    modal.classList.add("show");
}

// ------------------------------
// Modal schließen
// ------------------------------
document.getElementById("edit-cancel").addEventListener("click", () => {
    document.getElementById("editModal").classList.remove("show");
});

// ------------------------------
// Update speichern
// ------------------------------
document.getElementById("edit-form").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("edit-id").value;
    const kennzeichen = document.getElementById("edit-licensePlate").value.trim();
    const modell = document.getElementById("edit-model").value.trim();
    const sitze = parseInt(document.getElementById("edit-capacity").value);
    const ausstattung = document.getElementById("edit-equipment").value.trim();

    const updated = { kennzeichen, modell, sitze, ausstattung };

    try {
        const res = await fetch(`${API_BASE}/update/${id}`, {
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

        document.getElementById("editModal").classList.remove("show");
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
        const res = await fetch(`${API_BASE}/delete/${id}`, {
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
