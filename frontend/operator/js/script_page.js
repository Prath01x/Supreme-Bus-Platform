// Tabs umschalten + Initial-Setup
const tabs = document.querySelectorAll(".tabs li");
const contents = document.querySelectorAll(".tab-content");
const main = document.querySelector("main");

function activateTab(target) {
    tabs.forEach(t => t.classList.remove("active"));
    contents.forEach(c => c.classList.remove("active"));

    const tabEl = document.querySelector(`.tabs li[data-tab="${target}"]`);
    const contentEl = document.getElementById(target);
    if (tabEl) tabEl.classList.add("active");
    if (contentEl) contentEl.classList.add("active");

    main.classList.toggle("addVehicleWide", target === "addVehicle");
}

tabs.forEach(tab => {
    tab.addEventListener("click", () => activateTab(tab.dataset.tab));
});

document.addEventListener("DOMContentLoaded", () => {
    const initial = document.querySelector(".tabs li.active")?.dataset.tab
        || contents[0]?.id;
    activateTab(initial);
    loadVehicles(); // beim Laden gleich Fahrzeugliste holen
});

// ------------------------------
// API-Basis
// ------------------------------
const API_BASE = "http://localhost:8083/api/fahrzeuge";

// ------------------------------
// Fahrzeug anlegen
// ------------------------------
const vehicleForm = document.getElementById("vehicle-form");
const listContainer = document.querySelector("#addVehicle .col-right .placeholder");

vehicleForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const kennzeichen = document.getElementById("licensePlate").value.trim();
    const modell = document.getElementById("model").value.trim();
    const sitze = parseInt(document.getElementById("capacity").value.trim());
    const ausstattung = document.getElementById("equipment").value.trim();

    if (!kennzeichen || !modell || !sitze) {
        alert("Bitte Kennzeichen, Modell und Kapazität eingeben!");
        return;
    }

    const fahrzeugDtoIn = {
        kennzeichen,
        modell,
        sitze,
        ausstattung
    };

    try {
        const res = await fetch(`${API_BASE}/create`, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(fahrzeugDtoIn)
        });

        if (!res.ok) {
            alert("Fahrzeug konnte nicht angelegt werden!");
            return;
        }

        const result = await res.json();
        console.log("Fahrzeug gespeichert:", result);

        // Formular zurücksetzen & Liste aktualisieren
        vehicleForm.reset();
        await loadVehicles();

    } catch (err) {
        console.error("Fehler beim Anlegen:", err);
        alert("Server nicht erreichbar!");
    }
});

// ------------------------------
// Fahrzeugliste laden (mit Löschbutton)
// ------------------------------
async function loadVehicles() {
    try {
        const res = await fetch(`${API_BASE}/all`, {
            headers: { "Accept": "application/json" }
        });

        if (!res.ok) {
            listContainer.innerHTML = "Fehler beim Laden der Fahrzeuge.";
            return;
        }

        const vehicles = await res.json();
        console.log("Geladene Fahrzeuge:", vehicles);

        if (vehicles.length === 0) {
            listContainer.innerHTML = "<em>Keine Fahrzeuge vorhanden.</em>";
            return;
        }

        // Anzeige generieren – jetzt mit Löschbuttons
        listContainer.innerHTML = vehicles.map(v => {
            const emoji = v.sitze > 10 ? "🚌" : v.sitze > 2 ? "🚙" : "🚗";
            const modellText = v.modell ? v.modell : "unbekannt";
            const ausstattText = v.ausstattung ? v.ausstattung : "-";

            return `
        <div class="vehicle-entry" data-id="${v.id}">
            <div class="license">${emoji} ${v.kennzeichen}</div>
            <div class="info-line"><span class="label">Modell:</span> <span class="value">${modellText}</span></div>
            <div class="info-line"><span class="label">Sitze:</span> <span class="value">${v.sitze}</span></div>
            <div class="info-line"><span class="label">Ausstattung:</span> <span class="value">${ausstattText}</span></div>
            <div class="button-row">
                <button class="edit-btn" data-id="${v.id}">✏️ Bearbeiten</button>
                <button class="delete-btn" data-id="${v.id}">🗑️ Löschen</button>
            </div>
        </div>
    `;
        }).join("");

// Event-Listener für Buttons
        document.querySelectorAll(".delete-btn").forEach(btn =>
            btn.addEventListener("click", async e => {
                const id = e.target.dataset.id;
                await deleteVehicle(id);
            })
        );

        document.querySelectorAll(".edit-btn").forEach(btn =>
            btn.addEventListener("click", e => openEditModal(e.target.dataset.id))
        );




        // Buttons mit Event-Listenern
        document.querySelectorAll(".delete-btn").forEach(btn => {
            btn.addEventListener("click", async (e) => {
                const id = e.target.dataset.id;
                await deleteVehicle(id);
            });
        });

    } catch (err) {
        console.error("Fehler beim Laden der Fahrzeugliste:", err);
        listContainer.innerHTML = "Server nicht erreichbar.";
    }
}

// ------------------------------
// Modal öffnen
// ------------------------------
function openEditModal(id) {
    const modal = document.getElementById("editModal");
    const fahrzeug = Array.from(document.querySelectorAll(".vehicle-entry"))
        .find(div => div.dataset.id === id);

    // Aktuelle Werte holen
    const kennzeichen = fahrzeug.querySelector(".license").textContent.split(" ").slice(1).join(" ").trim();
    const modell = fahrzeug.querySelector(".info-line:nth-child(2) .value").textContent;
    const sitze = fahrzeug.querySelector(".info-line:nth-child(3) .value").textContent;
    const ausstattung = fahrzeug.querySelector(".info-line:nth-child(4) .value").textContent;

    // Formular füllen
    document.getElementById("edit-id").value = id;
    document.getElementById("edit-licensePlate").value = kennzeichen;
    document.getElementById("edit-model").value = modell;
    document.getElementById("edit-capacity").value = sitze;
    document.getElementById("edit-equipment").value = ausstattung;

    modal.classList.add("show");
}

// ------------------------------
// Modal schließen
// ------------------------------
document.getElementById("edit-cancel").addEventListener("click", () => {
    document.getElementById("editModal").classList.remove("show");
});

// ------------------------------
// Update speichern
// ------------------------------
document.getElementById("edit-form").addEventListener("submit", async e => {
    e.preventDefault();

    const id = document.getElementById("edit-id").value;
    const kennzeichen = document.getElementById("edit-licensePlate").value.trim();
    const modell = document.getElementById("edit-model").value.trim();
    const sitze = parseInt(document.getElementById("edit-capacity").value);
    const ausstattung = document.getElementById("edit-equipment").value.trim();

    const updated = { kennzeichen, modell, sitze, ausstattung };

    try {
        const res = await fetch(`${API_BASE}/update/${id}`, {
            method: "PUT",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updated)
        });

        if (!res.ok) {
            alert("Update fehlgeschlagen!");
            return;
        }

        document.getElementById("editModal").classList.remove("show");
        await loadVehicles(); // Liste aktualisieren

    } catch (err) {
        console.error("Fehler beim Update:", err);
        alert("Server nicht erreichbar!");
    }
});


// ------------------------------
// Fahrzeug löschen
// ------------------------------
async function deleteVehicle(id) {
    if (!confirm("Fahrzeug wirklich löschen?")) return;

    try {
        const res = await fetch(`${API_BASE}/delete/${id}`, {
            method: "DELETE"
        });

        if (res.ok) {
            console.log(`Fahrzeug ${id} gelöscht.`);
            await loadVehicles(); // Liste aktualisieren
        } else if (res.status === 404) {
            alert("Fahrzeug nicht gefunden (evtl. schon gelöscht).");
        } else {
            alert("Fehler beim Löschen des Fahrzeugs.");
        }

    } catch (err) {
        console.error("Fehler beim Löschen:", err);
        alert("Server nicht erreichbar!");
    }
}
