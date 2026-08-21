document.addEventListener("DOMContentLoaded", () => {
    const username = localStorage.getItem("username");
    const authArea = document.getElementById("authArea");
    const displayUsername = document.getElementById("displayUsername");

    // Display logged-in user details on the navbar and setup user interface
    displayUsername.innerText = username;
    authArea.innerHTML = `
        <span>Welcome, <b>${username}</b></span>
        <a href="#" class="btn btn-danger" id="logoutBtn">Logout</a>
    `;

    // Handle logout event
    document.getElementById("logoutBtn").addEventListener("click", (e) => {
        e.preventDefault();
        localStorage.removeItem("username");
        window.location.href = "/login.html";
    });

    // Initialize map with user's visited countries and fetch initial stats
    loadMapAndCountries(username);
    updateStats(username);
});

/**
 * Fetches user's visited countries from the backend and initializes the jsVectorMap.
 * Configures map styles, interaction settings, and region click event handlers.
 * 
 * @param {string} username The active user's username
 */
async function loadMapAndCountries(username) {
    let visitedCountries = [];

    // Fetch user's previously visited countries from the API
    try {
        const response = await fetch(`/api/country/${username}`);
        if (response.ok) {
            const countries = await response.json();
            visitedCountries = countries.map(c => c.code);
        }
    } catch (err) {
        console.error("Error:", err);
    }

    // Create and render the interactive world map
    const map = new jsVectorMap({
        selector: "#map",
        map: "world",
        zoomOnScroll: true,
        regionsSelectable: true,
        selectedRegions: visitedCountries,
        regionStyle: {
            initial: {
                fill: '#c0c0c0',
                stroke: '#ffffff',
                strokeWidth: 0.5
            },
            hover: {
                fill: '#2a5298'
            },
            selected: {
                fill: '#28a745'
            }
        },
        // Handle region click events
        onRegionClick: async function(event, code) {
            const selectedRegions = map.getSelectedRegions();
            
            const isSelected = selectedRegions.includes(code);

            const endpoint = isSelected ? '/api/country/add' : '/api/country/remove';
            const success = await updateCountry(endpoint, username, code, map);

            if(success){
                await updateStats(username);
            }
        }
    });
}

/**
 * Sends a POST request to the backend to add or remove a country for the user.
 * 
 * @param {string} endpoint The API endpoint
 * @param {string} username The active user's username
 * @param {string} code The unique country code
 * @param {Object} map The jsVectorMap instance
 * @returns {boolean} True if the operation succeeded, false otherwise
 */
async function updateCountry(endpoint, username, code, map) {
    try {
        const response = await fetch(endpoint, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, code })
        });

        const text = await response.text();
        if (response.ok) {
            console.log(text);
            return true;
        } else {
            alert("Unsuccesful: " + text);
            return false;
        }
    } catch (err) {
        console.error("Connection Error:", err);
        return false;
    }
}

/**
 * Fetches updated user travel statistics from the backend and renders them on the UI.
 * 
 * @param {string} username The active user's username
 */
async function updateStats(username) {
    try {
        const response = await fetch(`/api/userstats/${username}`);
        if (response.ok) {
            const stats = await response.json();
            const statsInfo = document.getElementById("statsInfo");
            
            // Render statistics card
            statsInfo.innerHTML = `
                <div class="stats-card">
                    <p><b>Traveled Countries:</b> ${stats.visitedNum} / ${stats.totalNum}</p>
                    <p><b>Percentage:</b> %${stats.percentageNum.toFixed(1)}</p>
                    <hr>
                    <p><b>Traveled Area:</b> ${stats.visitedArea} / ${stats.totalArea}</p>
                    <p><b>Percentage:</b> %${stats.percentageArea.toFixed(1)}</p>
                </div>
            `;
        }
    } catch (err) {
        console.error("Stats Error:", err);
    }
}