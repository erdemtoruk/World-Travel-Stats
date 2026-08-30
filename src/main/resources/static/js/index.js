/**
 * Handles session status, navbar rendering, and welcome page dynamic buttons on load.
 */
document.addEventListener("DOMContentLoaded", () => {
    const username = localStorage.getItem("username");
    const authArea = document.getElementById("authArea");
    const welcomeActionArea = document.getElementById("welcomeActionArea");

    if (!username) {
        // Not logined
        authArea.innerHTML = `<a href="/login.html" class="btn btn-primary">Login</a>`;
        welcomeActionArea.innerHTML = `
            <p>Please log in or register to start tracking your travels.</p>
            <a href="/login.html" class="btn btn-primary">Login</a>
        `;
    } else {
        // Logined
        authArea.innerHTML = `
            <span class="username-display">Welcome, <b>${username}</b></span>
            <a href="#" class="btn btn-danger" id="logoutBtn">Logout</a>
        `;

        welcomeActionArea.innerHTML = `
            <h3>You are logged in as ${username}!</h3>
            <br>
            <a href="/map.html" class="btn btn-success">Go to Interactive Map 🗺️</a>
        `;

        document.getElementById("logoutBtn").addEventListener("click", async (e) => {
            e.preventDefault();
            await logoutUser();
        });
    }
});

async function logoutUser() {
    try {
        await fetch('/api/users/logout', { method: 'POST' });
        localStorage.removeItem("username");
        window.location.href = '/index.html';
    } catch (err) {
        console.error('Logout error', err);
    }
}

function loginAsGuest() {
    localStorage.setItem("username", "Guest");
    window.location.href = '/map.html';
}