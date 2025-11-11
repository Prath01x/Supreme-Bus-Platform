// Tabs umschalten + Initial-Setup
const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");
const main = document.querySelector("main");

function activateTab(target) {
    // reset
    tabs.forEach(t => t.classList.remove("active"));
    contents.forEach(c => c.classList.remove("active"));

    // activate
    const tabEl = document.querySelector(`.tabs li[data-tab="${target}"]`);
    const contentEl = document.getElementById(target);
    if (tabEl) tabEl.classList.add("active");
    if (contentEl) contentEl.classList.add("active");

    // nur Tab 1 breit machen
    main.classList.toggle("addVehicleWide", target === "addVehicle");
}

// Klick-Handler
tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

// wichtig: beim ersten Laden richtigen Zustand setzen
document.addEventListener("DOMContentLoaded", () => {
    const initial = document.querySelector(".tabs li.active")?.dataset.tab
        || contents[0]?.id;
    activateTab(initial);
});

// ------------------------------
// Fahrzeug anlegen
// ------------------------------




// ------------------------------
// Fahrzeug liste
// ------------------------------
