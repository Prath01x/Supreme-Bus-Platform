// js/script_auth.js
const API_BASE = "http://localhost:8081/api/kunden";

/**
 * Prüft, ob User eingeloggt ist
 * → sonst Redirect zur index.html
 */
export function requireAuth() {
    const token = localStorage.getItem("Token");
    if (!token) {
        window.location.href = "index.html";
    }
}

/**
 * Initialisiert Logout-Button + Welcome-Text
 */
export function initAuthUI() {
    const logoutBtn = document.getElementById("logout-btn");
    const welcome = document.getElementById("welcome-user");

    const username = localStorage.getItem("username");
    if (welcome && username) {
        welcome.textContent = `Willkommen, ${username}!`;
    }

    if (logoutBtn) {
        logoutBtn.addEventListener("click", logout);
    }
}

/**
 * Logout
 */
async function logout() {
    const token = localStorage.getItem("Token");

    try {
        if (token) {
            await fetch(`${API_BASE}/logout`, {
                method: "POST",
                headers: {
                    "Authorization": token
                }
            });
        }
    } catch (err) {
        console.warn("Logout fehlgeschlagen – Local Logout");
    }

    localStorage.clear();
    window.location.href = "index.html";
}
