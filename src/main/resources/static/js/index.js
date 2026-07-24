document.addEventListener("DOMContentLoaded", () => {
    const username = localStorage.getItem("username");
    const authArea = document.getElementById("authArea");

    if (username) {
        authArea.innerHTML = `
            <span><b>${username}</b></span>
            <a href="#" class="btn btn-danger" id="logoutBtn">Logout</a>
        `;

        // Logout
        document.getElementById("logoutBtn").addEventListener("click", (e) => {
            e.preventDefault();
            logout();
        });
    } else {
        authArea.innerHTML = `
            <a href="/login.html" class="btn">Login</a>
        `;
    }
});

function logout() {
    localStorage.removeItem("username");
    window.location.reload();
}