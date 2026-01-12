// js/script_api.js
const API_TICKETSHOP = "http://localhost:8082/api";
const API_BUSFLOTTE  = "http://localhost:8083/api";

export function getCustomerId() {

    return localStorage.getItem("userId") || localStorage.getItem("username");
}

export async function fetchJson(url, options = {}) {
    const res = await fetch(url, {
        headers: { Accept: "application/json", ...(options.headers || {}) },
        ...options
    });

    if (!res.ok) {
        const text = await res.text().catch(() => "");
        throw new Error(`${res.status} for ${url} ${text ? `| ${text}` : ""}`);
    }

    // manche endpoints liefern evtl. leer -> dann null
    const ct = res.headers.get("content-type") || "";
    if (!ct.includes("application/json")) return null;
    return res.json();
}

export async function getAllBookings() {
    return fetchJson(`${API_TICKETSHOP}/buchungen/all`);
}

export async function getBookingsByCustomer(customerId) {
    return fetchJson(`${API_TICKETSHOP}/buchungen/customer/${encodeURIComponent(customerId)}`);
}


export async function createBooking(customerId, angebotId) {
    return fetchJson(`${API_TICKETSHOP}/buchungen/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ customerId, angebotId })
    });
}

export function cancelBooking(bookingId) {
    return fetchJson(`${API_TICKETSHOP}/buchungen/stornieren/${bookingId}`, {
        method: "PUT"
    });
}

export function getOfferById(angebotId) {
    return fetchJson(`${API_BUSFLOTTE}/angebote/${angebotId}`);
}

export function getTripById(fahrtId) {
    return fetchJson(`${API_BUSFLOTTE}/fahrten/${fahrtId}`);
}

export function getAllOffers() {
    return fetchJson(`${API_BUSFLOTTE}/angebote/all`);
}