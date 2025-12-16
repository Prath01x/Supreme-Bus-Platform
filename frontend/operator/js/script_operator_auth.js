// js/script_operator_auth.js
const API_BASE = "http://localhost:8081/api/kunden";

/**
 * Guard: Nur eingeloggte User dürfen rein
 */
export function requireOperatorAuth() {
    const token = localStorage.getItem("Token");

    if (!token) {
        window.location.href = "index.html";
    }
}

/**
 * Init UI (Welcome + Logout)
 */
export function initOperatorAuthUI() {
    const logoutBtn = document.getElementById("logout-btn");
    const welcome = document.getElementById("operator-welcome");

    const username = localStorage.getItem("username");
    if (welcome && username) {
        welcome.textContent = `Willkommen, ${username} (Operator)`;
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
    } catch (e) {
        console.warn("Server Logout fehlgeschlagen – Local Logout");
    }

    localStorage.clear();
    window.location.href = "index.html";
}
