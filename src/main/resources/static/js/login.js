/**
 * Toggles between the login and registration forms on the UI.
 */
function toggleForms() {
    document.getElementById('login-box').classList.toggle('hidden');
    document.getElementById('register-box').classList.toggle('hidden');
    document.getElementById('response-message').innerText = '';
}

/**
 * Handles user registration by sending credentials to the backend API.
 */
async function register() {
    const username = document.getElementById('reg-username').value;
    const password = document.getElementById('reg-password').value;
    const msgBox = document.getElementById('response-message');

    try {
        const response = await fetch('/api/users/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        const text = await response.text();
        
        if (response.ok) {
            msgBox.className = 'message success';
            msgBox.innerText = text;
            setTimeout(toggleForms, 1500);
        } else {
            msgBox.className = 'message error';
            msgBox.innerText = text;
        }
    } catch (err) {
        msgBox.className = 'message error';
        msgBox.innerText = 'Connection error!';
    }
}

/**
 * Handles user login by authenticating credentials with the backend API.
 */
async function login() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;
    const msgBox = document.getElementById('response-message');

    try {
        const response = await fetch('/api/users/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        const text = await response.text();

        if (response.ok) {
            msgBox.className = 'message success';
            msgBox.innerText = text + ' Reditected to map page...';

            // Save active username to localStorage for session tracking
            localStorage.setItem("username", username);
            setTimeout(() => {
                window.location.href = '/index.html';
            }, 1500);
        } else {
            msgBox.className = 'message error';
            msgBox.innerText = text;
        }
    } catch (err) {
        msgBox.className = 'message error';
        msgBox.innerText = 'Connection Error!';
    }
}