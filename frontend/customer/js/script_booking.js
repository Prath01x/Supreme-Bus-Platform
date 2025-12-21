import {
    getAllBookings,
    cancelBooking,
    getTripById,
    getOfferById,
    getBookingsByCustomer,
    getCustomerId
} from "./script_api.js";

const offerCache = new Map(); // angebotId -> AngebotDTO|null
const tripCache  = new Map(); // fahrtId  -> FahrtDTO|null

let allBookings = [];
let baseBookings = [];        // <-- NEU: vorgefiltert nach mode
let filteredBookings = [];
let currentMode = "active";   // <-- NEU
let currentPage = 1;
const pageSize = 5;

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

async function cachedOffer(id) {
    if (!id) return null;
    if (offerCache.has(id)) return offerCache.get(id);
    try {
        const o = await getOfferById(id);
        offerCache.set(id, o);
        return o;
    } catch {
        offerCache.set(id, null);
        return null;
    }
}

async function cachedTrip(id) {
    if (!id) return null;
    if (tripCache.has(id)) return tripCache.get(id);
    try {
        const f = await getTripById(id);
        tripCache.set(id, f);
        return f;
    } catch {
        tripCache.set(id, null);
        return null;
    }
}

function canCancelByTrip(fahrtDto, status) {
    if (!fahrtDto?.abfahrtsZeit) return false;
    if (String(status || "").toUpperCase() === "CANCELLED") return false;

    const abfahrt = new Date(fahrtDto.abfahrtsZeit);
    const frist = new Date(abfahrt.getTime() - 24 * 60 * 60 * 1000);
    return new Date() < frist;
}

export function initBookingsTab(containerSelector = "#previousBookings .placeholder") {
    const container = document.querySelector(containerSelector);
    const pag = document.getElementById("booking-pagination");

    document.getElementById("search-booking-btn")?.addEventListener("click", () => {
        currentPage = 1;
        applyBookingFilter();
        renderBookings(container);
        renderPagination(pag);
    });

    document.getElementById("reset-booking-btn")?.addEventListener("click", () => {
        document.getElementById("search-booking-text").value = "";
        document.getElementById("search-booking-status").value = "";
        currentPage = 1;
        filteredBookings = allBookings.slice();
        renderBookings(container);
        renderPagination(pag);
    });

    pag?.addEventListener("click", (e) => {
        const btn = e.target.closest("button[data-page]");
        if (!btn) return;
        currentPage = Number(btn.dataset.page);
        renderBookings(container);
        renderPagination(pag);
    });

    container?.addEventListener("click", async (e) => {
        const btn = e.target.closest(".cancel-booking-btn");
        if (!btn) return;
        const id = btn.dataset.id;
        if (!confirm("Buchung wirklich stornieren?")) return;

        try {
            await cancelBooking(id);
            await loadBookings(containerSelector); // reload
        } catch (err) {
            console.error(err);
            alert("Fehler beim Stornieren");
        }
    });
}

export async function loadBookings(opts = {}) {
    const {
        containerSelector = "#previousBookings .placeholder",
        mode = "active"
    } = opts;

    currentMode = mode;

    const container = document.querySelector(containerSelector);
    const pag = document.getElementById("booking-pagination");
    if (!container) return;

    container.innerHTML = "<em>Lade Buchungen…</em>";

    const customerId = getCustomerId();
    if (!customerId) {
        container.innerHTML = "<em>Bitte einloggen, um Buchungen zu sehen.</em>";
        return;
    }

    allBookings = await getBookingsByCustomer(customerId);

    allBookings.sort((a, b) => new Date(b.bookingDate) - new Date(a.bookingDate));

    baseBookings = allBookings.filter(b => {
        const s = String(b.status || "").toUpperCase();
        return (mode === "completed") ? (s === "COMPLETED") : (s !== "COMPLETED");
    });

    filteredBookings = baseBookings.slice();
    currentPage = 1;

    renderBookings(container);
    renderPagination(pag);
}

function applyBookingFilter() {
    const q = (document.getElementById("search-booking-text")?.value ?? "").trim().toLowerCase();
    const status = (document.getElementById("search-booking-status")?.value ?? "").trim().toUpperCase();

    filteredBookings = baseBookings.filter(b => {
        const s = String(b.status || "").toUpperCase();
        if (status && s !== status) return false;

        if (!q) return true;

        const bookingDate = b.bookingDate ? formatDateString(b.bookingDate).toLowerCase() : "";
        const price = String(b.totalPrice ?? "").toLowerCase();

        return (
            bookingDate.includes(q) ||
            price.includes(q) ||
            s.toLowerCase().includes(q) ||
            String(b.bookingId).includes(q)
        );
    });
}

function pageSlice(list) {
    const start = (currentPage - 1) * pageSize;
    return list.slice(start, start + pageSize);
}

function renderPagination(pagEl) {
    if (!pagEl) return;
    const totalPages = Math.ceil(filteredBookings.length / pageSize);

    if (totalPages <= 1) {
        pagEl.innerHTML = "";
        return;
    }

    pagEl.innerHTML = Array.from({ length: totalPages }, (_, i) => {
        const p = i + 1;
        return `<button data-page="${p}" class="${p === currentPage ? "active" : ""}">${p}</button>`;
    }).join("");
}

function renderBookings(container) {
    // Filter aktualisieren (nur wenn Suchfelder existieren und benutzt werden)
    // -> wenn du willst: immer filter anwenden, dann fühlt es sich live an.
    applyBookingFilter();

    const items = pageSlice(filteredBookings);

    if (!items.length) {
        container.innerHTML = "<em>Keine Buchungen gefunden.</em>";
        return;
    }

    // schnell rendern (Placeholder)
    container.innerHTML = items.map(b => `
    <div class="booking-entry persisted" id="booking-${b.bookingId}">
      <div class="info-line"><span class="label">Gebucht am:</span><span class="value">${formatDateString(b.bookingDate)}</span></div>
      <div class="info-line"><span class="label">Fahrt:</span><span class="value"><em>Lade…</em></span></div>
      <div class="info-line"><span class="label">Angebot:</span><span class="value"><em>Lade…</em></span></div>
      <div class="info-line"><span class="label">Preis:</span><span class="value">${b.totalPrice} €</span></div>
      <div class="info-line"><span class="label">Status:</span><span class="value">${b.status}</span></div>
    </div>
  `).join("");

    // Details nachladen pro Card
    items.forEach(async (b) => {
        const el = document.getElementById(`booking-${b.bookingId}`);
        if (!el) return;

        const posten0 = b.posten?.[0];
        const angebotId = posten0?.angebotId;
        const fahrtId   = posten0?.fahrtId;

        // Fahrt *primär* über fahrtId (damit es auch geht wenn Angebot gelöscht ist)
        const [fahrt, angebot] = await Promise.all([
            fahrtId ? cachedTrip(fahrtId) : Promise.resolve(null),
            angebotId ? cachedOffer(angebotId) : Promise.resolve(null)
        ]);

        const from = fahrt?.startHaltestelleName ?? "-";
        const to   = fahrt?.zielHaltestelleName ?? "-";

        const dep = fahrt?.abfahrtsZeit ? formatDateString(fahrt.abfahrtsZeit) : "-";
        const arr = fahrt?.ankunftsZeit ? formatDateString(fahrt.ankunftsZeit) : "-";

        const offerName = angebot?.name ?? (angebotId ? `Angebot #${angebotId} (nicht mehr verfügbar)` : "-");
        const offerType = angebot ? (angebot.istLastMinute ? "🔥 Last-Minute" : "Standard") : "";

        const showCancel = canCancelByTrip(fahrt, b.status);

        el.innerHTML = `
      <div class="info-line"><span class="label">Gebucht am:</span><span class="value">${formatDateString(b.bookingDate)}</span></div>
      <div class="info-line"><span class="label">Fahrt:</span><span class="value">${from} → ${to}</span></div>
      <div class="info-line"><span class="label">Abfahrt:</span><span class="value">${dep}</span></div>
      <div class="info-line"><span class="label">Ankunft:</span><span class="value">${arr}</span></div>
      <div class="info-line"><span class="label">Angebot:</span><span class="value">${offerName}${offerType ? ` (${offerType})` : ""}</span></div>
      <div class="info-line"><span class="label">Preis:</span><span class="value">${b.totalPrice} €</span></div>
      <div class="info-line"><span class="label">Status:</span><span class="value">${b.status}</span></div>
      ${showCancel ? `<button class="cancel-booking-btn" data-id="${b.bookingId}">Stornieren</button>` : ""}
    `;
    });
}