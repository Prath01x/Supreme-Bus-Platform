// ------------------------------
// Vehicle Form
// ------------------------------
const vehicleForm = document.getElementById("vehicle-form");
const listContainerVehicles = document.querySelector("#add-vehicle .col-right .placeholder");
let filteredVehicles = [];
let currentVehiclePage = 1;
let isSearchingVehicle = false;

vehicleForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const kennzeichen = document.getElementById("license-plate").value.trim();
    const modell = document.getElementById("model").value.trim();
    const sitze = parseInt(document.getElementById("capacity").value.trim());
    const ausstattung = document.getElementById("equipment").value.trim();

    if (!kennzeichen || !modell || !sitze)
        return alert("Bitte Kennzeichen, Modell und Kapazität eingeben!");

    const fahrzeugDtoIn = {
        kennzeichen,
        modell,
        sitze,
        ausstattung
    };

    try {
        await api("POST", "/fahrzeuge", fahrzeugDtoIn);
        vehicleForm.reset();
        await loadVehicles();
    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Server nicht erreichbar.");
    }
});

// ------------------------------
// Vehicle Loading & Pagination
// ------------------------------
async function loadVehicles(page = 1) {
    currentVehiclePage = page;
    try {
        const vehicles = await api("GET", "/fahrzeuge/all");
        filteredVehicles = vehicles;
        applyVehiclePagination();
        populateVehicleSelects(vehicles);
    } catch (err) {
        console.error("Fehler beim Laden der Fahrzeugliste:", err);
        listContainerVehicles.innerHTML = "Server nicht erreichbar.";
    }
}

function applyVehiclePagination() {
    const total = filteredVehicles.length;
    const totalPages = Math.ceil(total / pageSize);
    renderVehicleList();
    renderVehiclePagination(totalPages);
}

function renderVehicleList() {
    const start = (currentVehiclePage - 1) * pageSize;
    const end = start + pageSize;
    const items = filteredVehicles.slice(start, end);

    if (items.length === 0) return listContainerVehicles.innerHTML = "<em>Keine Fahrzeuge gefunden.</em>";

    listContainerVehicles.innerHTML = items.map(v => {
        const emoji = v.sitze > 10 ? "🚌" : v.sitze > 2 ? "🚙" : "🚗";
        return `
        <div class="vehicle-entry" data-id="${v.id}">
            <div class="license">${emoji} ${v.kennzeichen}</div>
            <div class="info-line"><span class="label">Modell:</span> <span class="value">${v.modell || "unbekannt"}</span></div>
            <div class="info-line"><span class="label">Sitze:</span> <span class="value">${v.sitze}</span></div>
            <div class="info-line"><span class="label">Ausstattung:</span> <span class="value">${v.ausstattung || "-"}</span></div>
            <div class="button-row">
                <button class="edit-vehicle-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                <button class="delete-vehicle-btn" data-id="${v.id}">🗑️ Löschen</button>
            </div>
        </div>`;
    }).join("");

    document.querySelectorAll(".edit-vehicle-btn").forEach(btn =>
        btn.addEventListener("click", e => openVehicleEditModal(e.target.dataset.id))
    );

    document.querySelectorAll(".delete-vehicle-btn").forEach(btn =>
        btn.addEventListener("click", e => deleteVehicle(e.target.dataset.id))
    );
}

function renderVehiclePagination(totalPages) {
    const pagination = document.getElementById("vehicle-pagination");
    if (totalPages <= 1) return pagination.innerHTML = "";

    let html = "";
    if (currentVehiclePage > 1) html += `<button onclick="changeVehiclePage(${currentVehiclePage-1})">◀</button>`;
    html += vehiclePageButton(1);
    if (currentVehiclePage > 3) html += `<span class="dots">...</span>`;

    const start = Math.max(2, currentVehiclePage - 1);
    const end = Math.min(totalPages-1, currentVehiclePage + 1);
    for (let i=start;i<=end;i++) html += vehiclePageButton(i);
    if (currentVehiclePage < totalPages-2) html += `<span class="dots">...</span>`;
    if (totalPages > 1) html += vehiclePageButton(totalPages);
    if (currentVehiclePage < totalPages) html += `<button onclick="changeVehiclePage(${currentVehiclePage+1})">▶</button>`;
    pagination.innerHTML = html;
}

function vehiclePageButton(n) {
    return `<button class="${n===currentVehiclePage?"active":""}" onclick="changeVehiclePage(${n})">${n}</button>`;
}

function changeVehiclePage(page) {
    currentVehiclePage = page;
    isSearchingVehicle ? searchVehicles(page) : loadVehicles(page);
}

// ------------------------------
// Vehicle Edit/Delete & Selects
// ------------------------------
function populateVehicleSelects(vehicles) {
    const vehicleSelect = document.getElementById("vehicle");
    const editVehicleSelect = document.getElementById("edit-vehicle");
    const searchVehicleSelect = document.getElementById("search-vehicle");
    [vehicleSelect, editVehicleSelect, searchVehicleSelect].forEach(sel => sel.querySelectorAll('option:not([value=""])').forEach(o => o.remove()));

    vehicles.forEach(v => {
        const option = document.createElement("option");
        option.value = v.id;
        option.textContent = v.kennzeichen + " | " + v.modell;
        vehicleSelect.appendChild(option);
        editVehicleSelect.appendChild(option.cloneNode(true));
        searchVehicleSelect.appendChild(option.cloneNode(true));
    });
}

// ------------------------------
// Search Funktionsalität
// ------------------------------

document.getElementById("search-vehicle-btn").addEventListener("click", () => {
    isSearchingVehicle = true;
    searchVehicles(1);
});

document.getElementById("reset-vehicle-btn").addEventListener("click", async () => {
    isSearchingVehicle = false;

    document.getElementById("search-model").value = "";
    document.getElementById("search-plate").value = "";
    document.getElementById("min-seats").value = "";
    document.getElementById("max-seats").value = "";

    await loadVehicles(1);
});

async function searchVehicles(page = 1) {
    currentVehiclePage = page;

    const modell = document.getElementById("search-model").value.trim();
    const plate = document.getElementById("search-plate").value.trim();
    const min = document.getElementById("min-seats").value.trim();
    const max = document.getElementById("max-seats").value.trim();

    const params = new URLSearchParams();
    if (modell) params.append("modell", modell);
    if (plate) params.append("kennzeichen", plate);
    if (min) params.append("min", min);
    if (max) params.append("max", max);

    try {
        filteredVehicles = await api("GET", `/fahrzeuge/search?${params.toString()}`);
        applyVehiclePagination();
    } catch (err) {
        console.error("Fehler bei der Suche:", err);
        listContainerVehicles.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openVehicleEditModal(id) {
    const fahrzeug = Array.from(document.querySelectorAll(".vehicle-entry")).find(div => div.dataset.id === id);

    // Aktuelle Werte holen
    const kennzeichen = fahrzeug.querySelector(".license").textContent.split(" ").slice(1).join(" ").trim();
    const modell = fahrzeug.querySelector(".info-line:nth-child(2) .value").textContent;
    const sitze = fahrzeug.querySelector(".info-line:nth-child(3) .value").textContent;
    const ausstattung = fahrzeug.querySelector(".info-line:nth-child(4) .value").textContent;

    // Formular füllen
    document.getElementById("edit-vehicle-id").value = id;
    document.getElementById("edit-license-plate").value = kennzeichen;
    document.getElementById("edit-model").value = modell;
    document.getElementById("edit-capacity").value = sitze;
    document.getElementById("edit-equipment").value = ausstattung;

    document.getElementById("edit-vehicle-modal").classList.add("show");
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
    const kennzeichen = document.getElementById("edit-license-plate").value.trim();
    const modell = document.getElementById("edit-model").value.trim();
    const sitze = parseInt(document.getElementById("edit-capacity").value);
    const ausstattung = document.getElementById("edit-equipment").value.trim();

    const updated = {
        kennzeichen,
        modell,
        sitze,
        ausstattung
    };

    try {
        await api("PUT", `/fahrzeuge/${id}`, updated);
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
        await api("DELETE", `/fahrzeuge/${id}`);
        console.log(`Fahrzeug ${id} gelöscht.`);
        await loadVehicles(); // Liste aktualisieren
    } catch (err) {
        if (err.status === 404) {
            alert("Fahrzeug nicht gefunden (evtl. schon gelöscht).");
        } else if (err.status) {
            alert("Fehler beim Löschen des Fahrzeugs.");
        } else {
            console.error("Fehler beim Löschen:", err);
            alert("Server nicht erreichbar!");
        }
    }
}
