import { getAllOffers, getTripById, createBooking, getAllBookings, getCustomerId } from "./script_api.js";
import { initOfferMap, setOfferRoute, geocodeOne } from "./script_angebote_map.js";

let allOffers = [];
let filteredOffers = [];
let currentOfferPage = 1;
const pageSize = 4;
let isSearching = false;

// => welche Fahrten sind aktuell (für diesen User) "aktiv gebucht"?
let bookedTripIds = new Set(); // Set<number>

function isBlockingStatus(status) {
    const s = String(status || "").toUpperCase();
    // NUR aktive Buchungen blockieren:
    return s === "CONFIRMED" || s === "PENDING";
    // Cancelled blockiert NICHT => danach wieder buchbar ✅
}

async function refreshBookedTrips() {
    const customerId = getCustomerId();
    bookedTripIds = new Set();

    if (!customerId) return;

    const all = await getAllBookings();
    const mine = all.filter(b => String(b.customerId) === String(customerId));

    for (const b of mine) {
        if (!isBlockingStatus(b.status)) continue;
        const posten = Array.isArray(b.posten) ? b.posten : [];
        for (const p of posten) {
            if (p?.fahrtId != null) bookedTripIds.add(Number(p.fahrtId));
        }
    }
}

function formatDateString(isoString) {
    if (!isoString) return "-";
    const d = new Date(isoString);
    if (isNaN(d.getTime())) return String(isoString);

    const day = String(d.getDate()).padStart(2, "0");
    const month = d.getMonth();
    const year = d.getFullYear();
    const hour = String(d.getHours()).padStart(2, "0");
    const min = String(d.getMinutes()).padStart(2, "0");
    const monthNames = ["Januar","Februar","März","April","Mai","Juni","Juli","August","September","Oktober","November","Dezember"];
    return `${day}. ${monthNames[month]} ${year}, ${hour}:${min} Uhr`;
}

export function initOffersTab() {
    document.getElementById("search-offer-btn")?.addEventListener("click", () => {
        isSearching = true;
        searchOffers(1);
    });

    document.getElementById("reset-offer-btn")?.addEventListener("click", () => {
        isSearching = false;
        document.getElementById("search-offer-name").value = "";
        document.getElementById("search-offer-last-minute").value = "";
        filteredOffers = allOffers;
        applyOfferPagination();
    });

    document.getElementById("offer-pagination")?.addEventListener("click", (e) => {
        const btn = e.target.closest("button[data-page]");
        if (!btn) return;
        changeOfferPage(Number(btn.dataset.page));
    });

    document.querySelector("#bookDrive .offer-list")?.addEventListener("click", (e) => {
        const card = e.target.closest(".offer-card");
        if (!card) return;
        onOfferSelected(card).catch(console.error);
    });

    // "Jetzt buchen" rechts
    document.querySelector("#bookDrive .offer-details")?.addEventListener("click", async (e) => {
        const btn = e.target.closest(".book-offer-btn");
        if (!btn) return;

        const angebotId = Number(btn.dataset.offerId);
        const fahrtId = Number(btn.dataset.fahrtId);

        const customerId = getCustomerId();
        if (!customerId) {
            alert("Bitte erst einloggen, bevor du buchst.");
            return;
        }

        // Wenn aktiv gebucht -> block
        if (fahrtId && bookedTripIds.has(fahrtId)) {
            alert("Diese Fahrt ist bereits aktiv gebucht (Confirmed/Pending).");
            return;
        }

        try {
            const data = await createBooking(customerId, angebotId);
            alert(`Buchung erfolgreich! ID: ${data.bookingId}`);

            // nach Buchung aktualisieren => Button wird grau
            await refreshBookedTrips();
            renderOfferList();
        } catch (err) {
            console.error(err);
            alert("Fehler beim Erstellen der Buchung");
        }
    });
}

export async function loadOffersForBooking(page = 1) {
    currentOfferPage = page;
    allOffers = await getAllOffers();
    filteredOffers = allOffers;

    // WICHTIG: vor Rendern die aktiven Buchungen laden
    await refreshBookedTrips();

    applyOfferPagination();
}

function applyOfferPagination() {
    const totalPages = Math.ceil(filteredOffers.length / pageSize);
    renderOfferList();
    renderOfferPagination(totalPages);
}

function renderOfferList() {
    const left = document.querySelector("#bookDrive .offer-list");
    if (!left) return;

    const start = (currentOfferPage - 1) * pageSize;
    const end = start + pageSize;
    const items = filteredOffers.slice(start, end);

    if (!items.length) {
        left.innerHTML = "<em>Keine Angebote gefunden.</em>";
        return;
    }

    left.innerHTML = items.map(o => {
        const tripId = Number(o.fahrtId);
        const isBooked = tripId && bookedTripIds.has(tripId);

        return `
      <div class="offer-card ${isBooked ? "is-booked" : ""}"
           data-offer-id="${o.id}" data-fahrt-id="${o.fahrtId}">
        <div class="info-line"><span class="label">Name:</span><span class="value">${o.name ?? "-"}</span></div>
        <div class="info-line"><span class="label">Beschreibung:</span><span class="value">${o.beschreibung ?? "-"}</span></div>
        <div class="info-line"><span class="label">Rabatt:</span><span class="value">${o.rabattProzent ?? 0}%</span></div>
        <div class="info-line"><span class="label">Gültig bis:</span><span class="value">${o.gueltigBis ?? "-"}</span></div>
        <div class="info-line"><span class="label">Typ:</span><span class="value">${o.istLastMinute ? "🔥 Last-Minute" : "Standard"}</span></div>
        ${isBooked ? `<div class="badge-booked">Bereits gebucht</div>` : ``}
      </div>
    `;
    }).join("");
}

function renderOfferPagination(totalPages) {
    const pag = document.getElementById("offer-pagination");
    if (!pag) return;

    if (totalPages <= 1) {
        pag.innerHTML = "";
        return;
    }

    pag.innerHTML = Array.from({ length: totalPages }, (_, i) => {
        const p = i + 1;
        return `<button data-page="${p}" class="${p === currentOfferPage ? "active" : ""}">${p}</button>`;
    }).join("");
}

function changeOfferPage(page) {
    currentOfferPage = page;
    isSearching ? searchOffers(page) : applyOfferPagination();
}

function searchOffers(page = 1) {
    currentOfferPage = page;

    const name = document.getElementById("search-offer-name")?.value?.toLowerCase() ?? "";
    const lastMinute = document.getElementById("search-offer-last-minute")?.value ?? "";

    filteredOffers = allOffers.filter(o => {
        let ok = true;
        if (name) ok = ok && (o.name ?? "").toLowerCase().includes(name);
        if (lastMinute === "true") ok = ok && o.istLastMinute === true;
        if (lastMinute === "false") ok = ok && !o.istLastMinute;
        return ok;
    });

    applyOfferPagination();
}

async function onOfferSelected(card) {
    const cards = document.querySelectorAll("#bookDrive .offer-card");
    cards.forEach(c => c.classList.remove("active"));
    card.classList.add("active");

    const angebotId = Number(card.dataset.offerId);
    const fahrtId = Number(card.dataset.fahrtId);

    const right = document.querySelector("#bookDrive .offer-details");
    if (!right) return;

    right.innerHTML = "<em>Lade Fahrtdetails...</em>";
    const f = await getTripById(fahrtId);

    const isBooked = fahrtId && bookedTripIds.has(fahrtId);

    right.innerHTML = `
    <h3>Angebotsdetails</h3>

    <div class="info-line"><span class="label">Abfahrt:</span><span class="value">${formatDateString(f.abfahrtsZeit)}</span></div>
    <div class="info-line"><span class="label">Ankunft:</span><span class="value">${formatDateString(f.ankunftsZeit)}</span></div>
    <div class="info-line"><span class="label">Start:</span><span class="value">${f.startHaltestelleName}</span></div>
    <div class="info-line"><span class="label">Ziel:</span><span class="value">${f.zielHaltestelleName}</span></div>
    <div class="info-line"><span class="label">Grundpreis:</span><span class="value">${f.grundpreis} €</span></div>

    <div id="offerRouteInfo" class="offer-routeinfo">Route wird geladen…</div>
    <div id="offerMap" class="offer-map"></div>

    <button class="book-drive-btn book-offer-btn ${isBooked ? "disabled" : ""}"
            data-offer-id="${angebotId}"
            data-fahrt-id="${fahrtId}"
            ${isBooked ? "disabled" : ""}>
      ${isBooked ? "Bereits gebucht" : "Jetzt buchen"}
    </button>
  `;

    initOfferMap("offerMap");

    let start = (f.startLat && f.startLon) ? { lat: f.startLat, lon: f.startLon } : null;
    let end   = (f.zielLat && f.zielLon)   ? { lat: f.zielLat,  lon: f.zielLon }  : null;

    if (!start) start = await geocodeOne(f.startHaltestelleName);
    if (!end)   end   = await geocodeOne(f.zielHaltestelleName);

    const infoEl = document.getElementById("offerRouteInfo");
    if (!start || !end) {
        if (infoEl) infoEl.textContent = "Koordinaten für Route nicht gefunden.";
        return;
    }

    setOfferRoute(start, end);
}