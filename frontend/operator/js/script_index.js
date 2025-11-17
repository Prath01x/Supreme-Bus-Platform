// Elemente
const loginMsg = document.getElementById('login-msg');
const formLogin = document.getElementById('form-login');

// Feedback anzeigen
function showMsg(text, ok = true) {
    loginMsg.innerHTML = `<div class="msg ${ok ? 'ok' : 'error'}">${text}</div>`;
}

// ------------------------------
// Login
// ------------------------------
const API_BASE = "http://localhost:8081/api/operator";

async function login() {
    const benutzername = document.getElementById("login-username").value.trim();
    const passwort = document.getElementById("login-password").value.trim();

    if (!benutzername || !passwort) {
        showMsg("Bitte Benutzername und Passwort eingeben.", false);
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/login`, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ benutzername, passwort })
        });

        if (!res.ok) {
            showMsg("Login fehlgeschlagen! Benutzername oder Passwort falsch oder Sie sind kein Operator.", false);
            return;
        }

        const result = await res.json();
        console.log("Login erfolgreich:", result);

        // Speichere Benutzername & ID im Local Storage
        localStorage.setItem("username", benutzername);
        localStorage.setItem("userId", result.id);
        localStorage.setItem("Token", "Test"); // später SecurityManager-Token

        // Erfolgsmeldung mit Benutzername
        showMsg(`Login erfolgreich! Willkommen zurück, ${benutzername}!`, true);

        // Weiterleitung
        setTimeout(() => (window.location.href = "dashboard.html"), 1500);

    } catch (err) {
        console.error("Netzwerkfehler:", err);
        showMsg("Verbindungsfehler zum Server.", false);
    }
}

// ------------------------------
// Events mit Formularen verknüpfen
// ------------------------------
formLogin.addEventListener("submit", async e => {
    e.preventDefault();
    await login();
});