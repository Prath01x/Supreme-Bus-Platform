// Tabs & Elemente
const tabLogin = document.getElementById('tab-login');
const tabRegister = document.getElementById('tab-register');
const formLogin = document.getElementById('form-login');
const formRegister = document.getElementById('form-register');
const gotoRegister = document.getElementById('goto-register');
const gotoLogin = document.getElementById('goto-login');
const loginMsg = document.getElementById('login-msg');
const regMsg = document.getElementById('reg-msg');

// Tabs umschalten
function showTab(tab) {
    if (tab === 'login') {
        tabLogin.classList.add('active');
        tabRegister.classList.remove('active');
        formLogin.style.display = '';
        formRegister.style.display = 'none';
    } else {
        tabRegister.classList.add('active');
        tabLogin.classList.remove('active');
        formRegister.style.display = '';
        formLogin.style.display = 'none';
    }
    loginMsg.innerHTML = '';
    regMsg.innerHTML = '';
}

tabLogin.addEventListener('click', () => showTab('login'));
tabRegister.addEventListener('click', () => showTab('register'));
gotoRegister.addEventListener('click', e => {
    e.preventDefault();
    showTab('register');
});
gotoLogin.addEventListener('click', () => showTab('login'));

// Feedback anzeigen
function showMsg(container, text, ok = true) {
    container.innerHTML = `<div class="msg ${ok ? 'ok' : 'error'}">${text}</div>`;
}

// ------------------------------
// Registrierung
// ------------------------------
const API_BASE = "http://localhost:8081/api/kunden";

async function register() {
    const benutzername = document.getElementById('reg-username').value.trim();
    const passwort = document.getElementById('reg-password').value.trim();
    const vorname = document.getElementById('reg-vorname')?.value?.trim() || "";
    const nachname = document.getElementById('reg-nachname')?.value?.trim() || "";
    const email = document.getElementById('reg-email')?.value?.trim() || "";
    const strasse = document.getElementById('reg-strasse')?.value?.trim() || "";
    const plz = document.getElementById('reg-plz')?.value?.trim() || "";
    const ort = document.getElementById('reg-ort')?.value?.trim() || "";

    if (!benutzername || !passwort) {
        showMsg(regMsg, "Bitte Benutzername und Passwort angeben.", false);
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/register`, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                benutzername,
                passwort,
                email,
                vorname,
                nachname,
                strasse,
                plz,
                ort
            })
        });

        if (!res.ok) {
            showMsg(regMsg, "Registrierung fehlgeschlagen! Benutzername oder E-Mail bereits vergeben.", false);
            return;
        }

        const result = await res.json();
        console.log("Registrierung erfolgreich:", result);

        // Benutzer automatisch „einloggen“
        localStorage.setItem("username", benutzername);
        localStorage.setItem("userId", result.id);
        localStorage.setItem("Token", "Test"); // Platzhalter für SecurityManager-Token

        // Erfolgsmeldung
        showMsg(regMsg, `Registrierung erfolgreich! Willkommen, ${benutzername}!`, true);

        // Weiterleitung nach kurzer Pause
        setTimeout(() => (window.location.href = "dashboard.html"), 1500);

    } catch (err) {
        console.error("Netzwerkfehler:", err);
        showMsg(regMsg, "Verbindungsfehler zum Server.", false);
    }
}


// ------------------------------
// Login
// ------------------------------
async function login() {
    const benutzername = document.getElementById("login-username").value.trim();
    const passwort = document.getElementById("login-password").value.trim();

    if (!benutzername || !passwort) {
        showMsg(loginMsg, "Bitte Benutzername und Passwort eingeben.", false);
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
            showMsg(loginMsg, "Login fehlgeschlagen! Benutzername oder Passwort falsch.", false);
            return;
        }

        const result = await res.json();
        console.log("Login erfolgreich:", result);

        // Speichere Benutzername & ID im Local Storage
        localStorage.setItem("username", benutzername);
        localStorage.setItem("userId", result.id);
        localStorage.setItem("Token", "Test"); // später SecurityManager-Token

        // Erfolgsmeldung mit Benutzername
        showMsg(loginMsg, `Login erfolgreich! Willkommen zurück, ${benutzername}!`, true);

        // Weiterleitung
        setTimeout(() => (window.location.href = "dashboard.html"), 1500);

    } catch (err) {
        console.error("Netzwerkfehler:", err);
        showMsg(loginMsg, "Verbindungsfehler zum Server.", false);
    }
}



// ------------------------------
// Events mit Formularen verknüpfen
// ------------------------------
formRegister.addEventListener("submit", async e => {
    e.preventDefault();
    await register();
});

formLogin.addEventListener("submit", async e => {
    e.preventDefault();
    await login();
});
