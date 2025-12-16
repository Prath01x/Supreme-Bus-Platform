// js/script_main.js
import { initTabs } from "./script_tabs.js";
import { initOffersTab, loadOffersForBooking } from "./script_offers.js";
import { initBookingsTab, loadBookings } from "./script_booking.js";
import { requireAuth, initAuthUI } from "./script_auth.js";

document.addEventListener("DOMContentLoaded", async () => {

    requireAuth();     // Guard
    initAuthUI();      // Willkommen + Logout

    // UI/Handler initialisieren (nur 1x!)
    initOffersTab();
    initBookingsTab(); // Container kannst du auch hier übergeben, wenn dein Modul das braucht

    // Tabs verdrahten
    initTabs(async (tabId) => {
        if (tabId === "bookDrive") {
            await loadOffersForBooking(1);
        }

        if (tabId === "previousBookings") {
            await loadBookings("#previousBookings .placeholder");
        }

        if (tabId === "completedBookings") {
            await loadBookings("#completedBookings .placeholder");
        }
    });

    // initialer Load (wenn bookDrive aktiv ist)
    await loadOffersForBooking(1);
});