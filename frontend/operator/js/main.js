// ------------------------------
// Tabs umschalten + Initial-Setup
// ------------------------------
const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");
const pageSize = 5;

function activateTab(target) {
    tabs.forEach(t => t.classList.remove("active"));
    contents.forEach(c => c.classList.remove("active"));

    const tabEl = document.querySelector(`.tabs li[data-tab="${target}"]`);
    const contentEl = document.getElementById(target);
    if (tabEl) tabEl.classList.add("active");
    if (contentEl) contentEl.classList.add("active");

    const main = document.querySelector("main");
    main.classList.toggle("add-vehicle-wide", target === "add-vehicle");
    main.classList.toggle("add-stop-wide", target === "add-stop");
    main.classList.toggle("add-schedule-wide", target === "add-schedule");
    main.classList.toggle("add-offer-wide", target === "add-offer");
    main.classList.toggle("add-statistics-wide", target === "statistics");
}

tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

document.addEventListener("DOMContentLoaded", () => {
    const initial = document.querySelector(".tabs li.active")?.dataset.tab || contents[0]?.id;
    activateTab(initial);

    if (document.getElementById("add-vehicle")) loadVehicles?.();
    if (document.getElementById("add-stop")) loadStops?.();
    if (document.getElementById("add-schedule")) loadSchedules?.();
    if (document.getElementById("add-offer")) {
        loadOffers?.();
        loadOfferFahrten?.();
    }


});
// ------------------------------
// API-Basis
// ------------------------------
const API_BASE = "http://localhost:8083/api";

// Hilfsmethode (Ersatz für fetch)
async function api(method, endpoint, data = null, options = {}) {
    const config = {
        method,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    };
    if (data !== null) {
        config.body = JSON.stringify(data);
    }
    const response = await fetch(API_BASE + endpoint, config);
    let parsed;
    const text = await response.text();
    try {
        parsed = text ? JSON.parse(text) : null;
    } catch {
        parsed = text;
    }
    if (!response.ok) {
        throw {
            status: response.status,
            statusText: response.statusText,
            body: parsed
        };
    }
    return parsed;
}