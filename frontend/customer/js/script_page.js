// js/script_page.js
document.addEventListener("DOMContentLoaded", () => {
    const tabs     = document.querySelectorAll(".tabs li[data-tab]");
    const contents = document.querySelectorAll(".tab-content");

    // Damit loadOffers nur beim ersten Öffnen von "Angebote buchen" aufgerufen wird
    let offersLoaded = false;

    function activateTab(tab) {
        const targetId = tab.dataset.tab;
        const targetContent = document.getElementById(targetId);

        if (!targetContent) {
            console.warn("Kein Tab-Content mit ID:", targetId);
            return;
        }

        // Alle Tabs/Contents zurücksetzen
        tabs.forEach(t => t.classList.remove("active"));
        contents.forEach(c => c.classList.remove("active"));

        // Aktiven Tab + Content setzen
        tab.classList.add("active");
        targetContent.classList.add("active");

        // Wenn "Angebote buchen" aktiv wird, einmalig Angebote laden
        if (targetId === "bookOffers" && !offersLoaded && typeof loadOffers === "function") {
            loadOffers();
            offersLoaded = true;
        }
    }

    // Click-Listener für Tabs
    tabs.forEach(tab => {
        tab.addEventListener("click", () => activateTab(tab));
    });

    // Initial den bereits als active markierten Tab aktivieren
    const initiallyActive = document.querySelector(".tabs li.active") || tabs[0];
    if (initiallyActive) {
        activateTab(initiallyActive);
    }
});