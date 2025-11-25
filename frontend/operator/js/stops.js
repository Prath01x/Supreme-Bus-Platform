// ------------------------------
// Stop Form
// ------------------------------
const stopForm = document.getElementById("stop-form");
const listContainerStops = document.querySelector("#add-stop .col-right .placeholder");
let filteredStops = [];
let currentStopPage = 1;
let isSearchingStop = false;

stopForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const name = document.getElementById("stop-name").value.trim();
    const stadt = document.getElementById("stop-city").value.trim();
    const address = document.getElementById("stop-address").value.trim();
    const longitude = parseFloat(document.getElementById("longitude").value);
    const latitude = parseFloat(document.getElementById("latitude").value);

    if (!name || !stadt) {
        return alert("Bitte Name und Stadt eingeben!");
    }

    // Build DTO - either with address OR coordinates
    const stopDtoIn = {
        name,
        stadt
    };

    if (address) {
        // Use address for geocoding
        stopDtoIn.adresse = address;
    } else if (!isNaN(longitude) && !isNaN(latitude)) {
        // Use direct coordinates
        stopDtoIn.positionDto = {
            longitude,
            latitude
        };
    } else {
        return alert("Bitte entweder eine Adresse ODER Koordinaten (Longitude & Latitude) eingeben!");
    }

    try {
        await api("POST", "/haltestellen", stopDtoIn);
        stopForm.reset();
        await loadStops();
        alert("Haltestelle erfolgreich erstellt!");
    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Fehler beim Erstellen der Haltestelle. Server nicht erreichbar oder Geocoding fehlgeschlagen.");
    }
});

// ------------------------------
// Stop Loading & Pagination
// ------------------------------
async function loadStops(page = 1) {
    currentStopPage = page;
    try {
        const stops = await api("GET", "/haltestellen/all");
        filteredStops = stops;
        applyStopPagination();
        populateStopSelects(stops);
    } catch (err) {
        console.error("Fehler beim Laden der Haltestellenliste:", err);
        listContainerStops.innerHTML = "Server nicht erreichbar.";
    }
}

function applyStopPagination() {
    const total = filteredStops.length;
    const totalPages = Math.ceil(total / pageSize);
    renderStopList();
    renderStopPagination(totalPages);
}

function renderStopList() {
    const start = (currentStopPage - 1) * pageSize;
    const end = start + pageSize;
    const items = filteredStops.slice(start, end);

    if (items.length === 0) return listContainerStops.innerHTML = "<em>Keine Haltestellen gefunden.</em>";

    listContainerStops.innerHTML = items.map(s => {
        return `
        <div class="stop-entry" data-id="${s.id}">
            <div class="info-line"><span class="label">Name:</span> <span class="value">${s.name}</span></div>
            <div class="info-line"><span class="label">Stadt:</span> <span class="value">${s.stadt}</span></div>
            <div class="info-line"><span class="label">Longitude:</span> <span class="value">${s.positionDto.longitude}</span></div>
            <div class="info-line"><span class="label">Latitude:</span> <span class="value">${s.positionDto.latitude}</span></div>
            <div class="button-row">
                <button class="edit-stop-btn" data-id="${s.id}">✏️ Bearbeiten</button>
                <button class="delete-stop-btn" data-id="${s.id}">🗑️ Löschen</button>
            </div>
        </div>`;
    }).join("");

    document.querySelectorAll(".edit-stop-btn").forEach(btn =>
        btn.addEventListener("click", e => openStopEditModal(e.target.dataset.id))
    );

    document.querySelectorAll(".delete-stop-btn").forEach(btn =>
        btn.addEventListener("click", e => deleteStop(e.target.dataset.id))
    );
}

function renderStopPagination(totalPages) {
    const pagination = document.getElementById("stop-pagination");
    if (totalPages <= 1) return pagination.innerHTML = "";

    let html = "";
    if (currentStopPage > 1) html += `<button onclick="changeStopPage(${currentStopPage-1})">◀</button>`;
    html += stopPageButton(1);
    if (currentStopPage > 3) html += `<span class="dots">...</span>`;

    const start = Math.max(2, currentStopPage - 1);
    const end = Math.min(totalPages-1, currentStopPage + 1);
    for (let i=start;i<=end;i++) html += stopPageButton(i);
    if (currentStopPage < totalPages-2) html += `<span class="dots">...</span>`;
    if (totalPages > 1) html += stopPageButton(totalPages);
    if (currentStopPage < totalPages) html += `<button onclick="changeStopPage(${currentStopPage+1})">▶</button>`;
    pagination.innerHTML = html;
}

function stopPageButton(n) {
    return `<button class="${n===currentStopPage?"active":""}" onclick="changeStopPage(${n})">${n}</button>`;
}

function changeStopPage(page) {
    currentStopPage = page;
    isSearchingStop ? searchStops(page) : loadStops(page);
}

// ------------------------------
// Stop Edit/Delete & Selects
// ------------------------------
function populateStopSelects(stops) {
    const stopSelect = document.getElementById("start-stop");
    const destinationSelect = document.getElementById("destination-stop");
    const editStopSelect = document.getElementById("edit-start-stop");
    const editDestinationSelect = document.getElementById("edit-destination-stop");
    const searchStartStop = document.getElementById("search-start-stop");
    const searchDestinationStop = document.getElementById("search-destination-stop");
    [stopSelect, destinationSelect, editStopSelect, editDestinationSelect, searchStartStop, searchDestinationStop].forEach(sel =>
        sel.querySelectorAll('option:not([value=""])').forEach(o => o.remove()));

    stops.forEach(s => {
        const option = document.createElement("option");
        option.value = s.id;
        option.textContent = s.name + " | " + s.stadt;
        stopSelect.appendChild(option);
        destinationSelect.appendChild(option.cloneNode(true));
        editStopSelect.appendChild(option.cloneNode(true));
        editDestinationSelect.appendChild(option.cloneNode(true));
        searchStartStop.appendChild(option.cloneNode(true));
        searchDestinationStop.appendChild(option.cloneNode(true));
    });
}

// ------------------------------
// Search Funktionsalität
// ------------------------------

document.getElementById("search-stop-btn").addEventListener("click", () => {
    isSearchingStop = true;
    searchStops(1);
});

document.getElementById("reset-stop-btn").addEventListener("click", async () => {
    isSearchingStop = false;

    document.getElementById("search-stop-name").value = "";
    document.getElementById("search-stop-city").value = "";
    document.getElementById("search-longitude").value = "";
    document.getElementById("search-latitude").value = "";

    await loadStops(1);
});

async function searchStops(page = 1) {
    currentStopPage = page;

    const name = document.getElementById("search-stop-name").value.trim();
    const stadt = document.getElementById("search-stop-city").value.trim();
    const longitude = parseFloat(document.getElementById("search-longitude").value);
    const latitude = parseFloat(document.getElementById("search-latitude").value);

    const params = new URLSearchParams();
    if (name) params.append("name", name);
    if (stadt) params.append("stadt", stadt);
    if (!isNaN(longitude)) params.append("longitude", longitude);
    if (!isNaN(latitude)) params.append("latitude", latitude);

    try {
        filteredStops = await api("GET", `/haltestellen/search?${params.toString()}`);
        applyStopPagination();
    } catch (err) {
        console.error("Fehler bei der Suche:", err);
        listContainerStops.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openStopEditModal(id) {
    const stop = Array.from(document.querySelectorAll(".stop-entry")).find(div => div.dataset.id === id);

    // Aktuelle Werte holen
    const name = stop.querySelector(".info-line:nth-child(1) .value").textContent;
    const stadt = stop.querySelector(".info-line:nth-child(2) .value").textContent;
    const longitude = stop.querySelector(".info-line:nth-child(3) .value").textContent;
    const latitude = stop.querySelector(".info-line:nth-child(4) .value").textContent;

    // Formular füllen
    document.getElementById("edit-stop-id").value = id;
    document.getElementById("edit-stop-name").value = name;
    document.getElementById("edit-stop-city").value = stadt;
    document.getElementById("edit-longitude").value = longitude;
    document.getElementById("edit-latitude").value = latitude;

    document.getElementById("edit-stop-modal").classList.add("show");
}

// ------------------------------
// Modal schließen
// ------------------------------
document.getElementById("edit-stop-cancel").addEventListener("click", () => {
    document.getElementById("edit-stop-modal").classList.remove("show");
});

// ------------------------------
// Update speichern
// ------------------------------
document.getElementById("edit-stop-form").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("edit-stop-id").value;
    const name = document.getElementById("edit-stop-name").value.trim();
    const stadt = document.getElementById("edit-stop-city").value.trim();
    const longitude = parseFloat(document.getElementById("edit-longitude").value);
    const latitude = parseFloat(document.getElementById("edit-latitude").value);

    const updated = {
        name,
        stadt,
        positionDto: {
            longitude,
            latitude
        }
    };

    try {
        await api("PUT", `/haltestellen/${id}`, updated);
        document.getElementById("edit-stop-modal").classList.remove("show");
        await loadStops(); // Liste aktualisieren
    } catch (err) {
        console.error("Fehler beim Update:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Haltestelle löschen
// ------------------------------
async function deleteStop(id) {
    if (!confirm("Haltestelle wirklich löschen?")) return;

    try {
        await api("DELETE", `/haltestellen/${id}`);
        console.log(`Haltestelle ${id} gelöscht.`);
        await loadStops(); // Liste aktualisieren
    } catch (err) {
        if (err.status === 404) {
            alert("Haltestelle nicht gefunden (evtl. schon gelöscht).");
        } else if (err.status) {
            alert("Fehler beim Löschen der Haltestelle.");
        } else {
            console.error("Fehler beim Löschen:", err);
            alert("Server nicht erreichbar!");
        }
    }
}
