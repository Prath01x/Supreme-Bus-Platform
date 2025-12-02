// ------------------------------
// Angebot Form / Liste / Suche
// ------------------------------
const offerForm = document.getElementById("offer-form");
const listContainerOffers = document.querySelector("#add-offer .col-right .placeholder");

let allOffers = [];
let filteredOffers = [];
let currentOfferPage = 1;
let isSearchingOffer = false;

// ------------------------------
// Angebote laden & Pagination
// ------------------------------
async function loadOffers(page = 1) {
    currentOfferPage = page;
    try {
        const offers = await api("GET", "/angebote/all");
        allOffers = offers;
        filteredOffers = offers;
        applyOfferPagination();
    } catch (err) {
        console.error("Fehler beim Laden der Angebote:", err);
        if (listContainerOffers) {
            listContainerOffers.innerHTML = "Server nicht erreichbar.";
        }
    }
}

function applyOfferPagination() {
    const total = filteredOffers.length;
    const totalPages = Math.ceil(total / pageSize);
    renderOfferList();
    renderOfferPagination(totalPages);
}

function renderOfferList() {
    if (!listContainerOffers) return;

    const start = (currentOfferPage - 1) * pageSize;
    const end = start + pageSize;
    const items = filteredOffers.slice(start, end);

    if (items.length === 0) {
        listContainerOffers.innerHTML = "<em>Keine Angebote gefunden.</em>";
        return;
    }

    listContainerOffers.innerHTML = items.map(a => {
        const rabattStr = a.rabattProzent != null ? `${a.rabattProzent} %` : "-";
        const fahrtStr = a.fahrtId != null ? a.fahrtId : "-";
        const gueltigBisStr = a.gueltigBis ?? "-";
        const lastMinuteStr = a.istLastMinute ? "Ja" : "Nein";
        const beschr = a.beschreibung ?? "";

        return `
        <div class="offer-entry" data-id="${a.id}">
            <div class="info-line"><span class="label">Name:</span> <span class="value">${a.name ?? ""}</span></div>
            <div class="info-line"><span class="label">Fahrt-ID:</span> <span class="value">${fahrtStr}</span></div>
            <div class="info-line"><span class="label">Rabatt:</span> <span class="value">${rabattStr}</span></div>
            <div class="info-line"><span class="label">Gültig bis:</span> <span class="value">${gueltigBisStr}</span></div>
            <div class="info-line"><span class="label">Last-Minute:</span> <span class="value">${lastMinuteStr}</span></div>
            <div class="info-line"><span class="label">Beschreibung:</span> <span class="value">${beschr}</span></div>
            <div class="button-row">
                <button class="delete-offer-btn" data-id="${a.id}">🗑️ Löschen</button>
            </div>
        </div>`;
    }).join("");

    document.querySelectorAll(".delete-offer-btn").forEach(btn =>
        btn.addEventListener("click", e => deleteOffer(e.target.dataset.id))
    );
}

function renderOfferPagination(totalPages) {
    const pagination = document.getElementById("offer-pagination");
    if (!pagination) return;

    if (totalPages <= 1) {
        pagination.innerHTML = "";
        return;
    }

    let html = "";
    if (currentOfferPage > 1) html += `<button onclick="changeOfferPage(${currentOfferPage-1})">◀</button>`;
    html += offerPageButton(1);
    if (currentOfferPage > 3) html += `<span class="dots">...</span>`;

    const start = Math.max(2, currentOfferPage - 1);
    const end = Math.min(totalPages - 1, currentOfferPage + 1);
    for (let i = start; i <= end; i++) html += offerPageButton(i);

    if (currentOfferPage < totalPages - 2) html += `<span class="dots">...</span>`;
    if (totalPages > 1) html += offerPageButton(totalPages);
    if (currentOfferPage < totalPages) html += `<button onclick="changeOfferPage(${currentOfferPage+1})">▶</button>`;

    pagination.innerHTML = html;
}

function offerPageButton(n) {
    return `<button class="${n === currentOfferPage ? "active" : ""}" onclick="changeOfferPage(${n})">${n}</button>`;
}

function changeOfferPage(page) {
    currentOfferPage = page;
    isSearchingOffer ? searchOffers(page) : loadOffers(page);
}

// ------------------------------
// Angebot erstellen (ein Button, Checkbox steuert Last-Minute)
// ------------------------------
if (offerForm) {
    offerForm.addEventListener("submit", async e => {
        e.preventDefault();
        await submitOffer();
    });
}

async function submitOffer() {
    const name = document.getElementById("offer-name").value.trim();
    const fahrtIdRaw = document.getElementById("offer-fahrt-id").value.trim();
    const beschreibung = document.getElementById("offer-description").value.trim();
    const rabattRaw = document.getElementById("offer-discount").value;
    const gueltigBis = document.getElementById("offer-valid-until").value;
    const istLastMinute = document.getElementById("offer-last-minute").checked;

    const rabattProzent = parseFloat(String(rabattRaw).replace(",", ".")); // Komma -> Punkt

    if (!name) {
        alert("Bitte einen Angebotsnamen eingeben!");
        return;
    }

    if (isNaN(rabattProzent)) {
        alert("Bitte einen gültigen Rabatt in % eingeben!");
        return;
    }

    if (!gueltigBis) {
        alert("Bitte ein Gültig-bis-Datum auswählen!");
        return;
    }

    const fahrt = fahrtIdRaw !== "" ? parseInt(fahrtIdRaw, 10) : null;

    const dto = {
        name,
        fahrt,
        beschreibung,
        rabattProzent,
        gueltigBis,
        istLastMinute
    };

    try {
        await api("POST", "/angebote", dto);
        offerForm.reset();
        await loadOffers();
        alert("Angebot erfolgreich gespeichert!");
    } catch (err) {
        console.error("Fehler beim Erstellen des Angebots:", err);
        alert("Fehler beim Erstellen des Angebots. Server nicht erreichbar oder Validierung fehlgeschlagen.");
    }
}

// ------------------------------
// Suche / Filter
// ------------------------------
const searchOfferBtn = document.getElementById("search-offer-btn");
const resetOfferBtn = document.getElementById("reset-offer-btn");

if (searchOfferBtn) {
    searchOfferBtn.addEventListener("click", () => {
        isSearchingOffer = true;
        searchOffers(1);
    });
}

if (resetOfferBtn) {
    resetOfferBtn.addEventListener("click", async () => {
        isSearchingOffer = false;

        document.getElementById("search-offer-name").value = "";
        document.getElementById("search-offer-fahrt-id").value = "";
        document.getElementById("search-offer-last-minute").value = "";

        await loadOffers(1);
    });
}

function searchOffers(page = 1) {
    currentOfferPage = page;

    const name = document.getElementById("search-offer-name").value.trim().toLowerCase();
    const fahrtIdStr = document.getElementById("search-offer-fahrt-id").value.trim();
    const lastMinuteFilter = document.getElementById("search-offer-last-minute").value; // "", "true", "false"

    filteredOffers = allOffers.filter(o => {
        let ok = true;

        if (name) {
            ok = ok && (o.name ?? "").toLowerCase().includes(name);
        }

        if (fahrtIdStr) {
            ok = ok && String(o.fahrtId ?? "").includes(fahrtIdStr);
        }

        if (lastMinuteFilter === "true") {
            ok = ok && o.istLastMinute === true;
        } else if (lastMinuteFilter === "false") {
            ok = ok && (o.istLastMinute === false || o.istLastMinute == null);
        }

        return ok;
    });

    applyOfferPagination();
}

// ------------------------------
// Angebot löschen
// ------------------------------
async function deleteOffer(id) {
    if (!confirm("Angebot wirklich löschen?")) return;

    try {
        await api("DELETE", `/angebote/${id}`);
        console.log(`Angebot ${id} gelöscht.`);
        await loadOffers(currentOfferPage);
    } catch (err) {
        if (err.status === 404) {
            alert("Angebot nicht gefunden (evtl. schon gelöscht).");
        } else if (err.status) {
            alert("Fehler beim Löschen des Angebots.");
        } else {
            console.error("Fehler beim Löschen:", err);
            alert("Server nicht erreichbar!");
        }
    }
}

// ------------------------------
// Fahrten für Angebots-Dropdown
// ------------------------------
async function loadOfferFahrten() {
    const select = document.getElementById("offer-fahrt-id");
    if (!select) return;

    // existierende Optionen (außer der leeren) löschen
    select.querySelectorAll("option:not([value=''])").forEach(o => o.remove());

    try {
        const fahrten = await api("GET", "/fahrten/all");

        fahrten.forEach(f => {
            const option = document.createElement("option");
            option.value = f.id;

            const startName = f.startHaltestelleName || `Start #${f.startHaltestelleId}`;
            const zielName = f.zielHaltestelleName || `Ziel #${f.zielHaltestelleId}`;

            let abfahrtText = "";
            if (f.abfahrtsZeit) {
                // Lokales Datum/Zeitformat
                const d = new Date(f.abfahrtsZeit);
                abfahrtText = " - " + d.toLocaleString("de-DE", {
                    year: "numeric",
                    month: "2-digit",
                    day: "2-digit",
                    hour: "2-digit",
                    minute: "2-digit"
                });
            }

            option.textContent = `${startName} → ${zielName}${abfahrtText}`;
            select.appendChild(option);
        });
    } catch (err) {
        console.error("Fehler beim Laden der Fahrten für Angebote:", err);
    }
}
