document.addEventListener("DOMContentLoaded", () => {
    const tabs = document.querySelectorAll(".tabs li");
    const tabContents = document.querySelectorAll(".tab-content");

    const API_BASE = "http://localhost:8083/api/angebote";
    const BUCHUNG_API = "http://localhost:8082/api/buchungen";

    // Tabs Funktionalität
    tabs.forEach(tab => {
        tab.addEventListener("click", () => {
            tabs.forEach(t => t.classList.remove("active"));
            tab.classList.add("active");
            const tabId = tab.dataset.tab;
            tabContents.forEach(tc => tc.classList.remove("active"));
            document.getElementById(tabId).classList.add("active");
        });
    });

    // Berechnet Effektivpreis
    function calculateEffektivPreis(grundpreis, rabattProzent) {
        return grundpreis - (grundpreis * rabattProzent / 100);
    }

    // Alle Angebote laden
    const loadAllOffers = async () => {
        const listEl = document.getElementById("all-offers-list");
        try {
            const res = await fetch(`${API_BASE}/all`);
            const data = await res.json();

            if (data.length === 0) {
                listEl.innerHTML = "<p>Keine Angebote vorhanden.</p>";
                return;
            }

            listEl.innerHTML = data.map(a => {
                const effektiv = a.grundpreis ? calculateEffektivPreis(parseFloat(a.grundpreis), parseFloat(a.rabattProzent)) : 0;
                return `
                    <div class="vehicle-entry">
                        <div><strong>${a.name}</strong> (${a.rabattProzent}% Rabatt)</div>
                        <div>${a.beschreibung || ''}</div>
                        <div>Gültig bis: ${a.gueltigBis}</div>
                        <div>Fahrt-ID: ${a.fahrt}</div>
                        <div>Preis: ${effektiv.toFixed(2)} €</div>
                        <div>Last-Minute: ${a.istLastMinute ? 'Ja' : 'Nein'}</div>
                        <div class="button-row">
                            <button onclick="deleteOffer(${a.id})">Löschen</button>
                            <button onclick="bookOffer(${a.id})">Buchen</button>
                        </div>
                    </div>
                `;
            }).join("");
        } catch (err) {
            listEl.innerHTML = "<p>Fehler beim Laden der Angebote.</p>";
            console.error(err);
        }
    };

    // Last-Minute Angebote laden
    const loadLastMinuteOffers = async () => {
        const listEl = document.getElementById("last-minute-list");
        try {
            const res = await fetch(`${API_BASE}/last-minute`);
            const data = await res.json();

            if (data.length === 0) {
                listEl.innerHTML = "<p>Keine Last-Minute Angebote vorhanden.</p>";
                return;
            }

            listEl.innerHTML = data.map(a => {
                const effektiv = a.grundpreis ? calculateEffektivPreis(parseFloat(a.grundpreis), parseFloat(a.rabattProzent)) : 0;
                return `
                    <div class="vehicle-entry">
                        <div><strong>${a.name}</strong> (${a.rabattProzent}% Rabatt)</div>
                        <div>${a.beschreibung || ''}</div>
                        <div>Gültig bis: ${a.gueltigBis}</div>
                        <div>Fahrt-ID: ${a.fahrt}</div>
                        <div>Preis: ${effektiv.toFixed(2)} €</div>
                        <div class="button-row">
                            <button onclick="deleteOffer(${a.id})">Löschen</button>
                            <button onclick="bookOffer(${a.id})">Buchen</button>
                        </div>
                    </div>
                `;
            }).join("");
        } catch (err) {
            listEl.innerHTML = "<p>Fehler beim Laden der Last-Minute Angebote.</p>";
            console.error(err);
        }
    };

    // Löschen
    window.deleteOffer = async (id) => {
        if (!confirm("Sind Sie sicher, dass Sie dieses Angebot löschen möchten?")) return;
        try {
            const res = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
            if (res.ok) {
                loadAllOffers();
                loadLastMinuteOffers();
            } else {
                alert("Löschen fehlgeschlagen.");
            }
        } catch (err) {
            console.error(err);
        }
    };

    // Buchen
    window.bookOffer = async (angebotId) => {
        const kundenId = prompt("Bitte Kundennamen oder ID eingeben:");
        if (!kundenId) return;

        const buchung = {
            customerId: kundenId,
            angebotIds: [{ angebotId: angebotId }] // ⚡ DTO-konform
        };

        try {
            const res = await fetch(`${BUCHUNG_API}/create`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(buchung)
            });

            if (res.ok) {
                alert("Buchung erfolgreich!");
            } else {
                const text = await res.text();
                console.error("Fehler Response:", text);
                alert("Buchung fehlgeschlagen!");
            }
        } catch (err) {
            console.error(err);
            alert("Buchung fehlgeschlagen!");
        }
    };

    // Formular: Effektivpreis berechnen
    const createOfferForm = document.getElementById("create-offer-form");
    const priceInput = document.getElementById("offer-discount");
    const fahrtInput = document.getElementById("offer-fahrt");
    const finalPriceEl = document.getElementById("offer-final-price");

    async function updateFinalPrice() {
        const fahrtId = parseInt(fahrtInput.value);
        const rabatt = parseFloat(priceInput.value) || 0;

        if (!fahrtId) {
            finalPriceEl.textContent = '0 €';
            return;
        }

        try {
            const res = await fetch(`http://localhost:8083/api/fahrten/${fahrtId}`);
            const fahrt = await res.json();
            const grundpreis = parseFloat(fahrt.grundpreis || 0);
            const effektiv = grundpreis - (grundpreis * rabatt / 100);
            finalPriceEl.textContent = effektiv.toFixed(2) + ' €';
        } catch (e) {
            finalPriceEl.textContent = '0 €';
        }
    }

    priceInput.addEventListener("input", updateFinalPrice);
    fahrtInput.addEventListener("input", updateFinalPrice);

    createOfferForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const offer = {
            name: document.getElementById("offer-name").value,
            beschreibung: document.getElementById("offer-description").value,
            fahrt: parseInt(document.getElementById("offer-fahrt").value),
            rabattProzent: parseFloat(document.getElementById("offer-discount").value),
            gueltigBis: document.getElementById("offer-valid-until").value,
            istLastMinute: document.getElementById("offer-last-minute").checked
        };
        try {
            const res = await fetch(`${API_BASE}`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(offer)
            });
            const data = await res.json();
            document.getElementById("create-offer-message").innerHTML = `<p>Angebot "${data.name}" erstellt!</p>`;
            createOfferForm.reset();
            finalPriceEl.textContent = '0 €';
            loadAllOffers();
            loadLastMinuteOffers();
        } catch (err) {
            document.getElementById("create-offer-message").innerHTML = `<p>Fehler beim Erstellen.</p>`;
            console.error(err);
        }
    });

    // Initiales Laden
    loadAllOffers();
    loadLastMinuteOffers();
});
