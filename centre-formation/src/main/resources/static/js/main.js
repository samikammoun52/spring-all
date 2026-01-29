// main.js - JWT helpers and UI logic

// Parse JWT payload
function parseJwt(token) {
    if (!token) return null;
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
        }).join(''));
        return JSON.parse(jsonPayload);
    } catch (e) {
        return null;
    }
}

// Store JWT in localStorage
function setJwt(token) {
    localStorage.setItem('jwt', token);
}

// Get JWT from localStorage
function getJwt() {
    return localStorage.getItem('jwt');
}

// Remove JWT from localStorage
function removeJwt() {
    localStorage.removeItem('jwt');
}

// Check if user is authenticated
function isAuthenticated() {
    const token = getJwt();
    if (!token) return false;
    const payload = parseJwt(token);
    if (!payload || !payload.exp) return false;
    // Check expiration (exp in seconds)
    return (payload.exp * 1000) > Date.now();
}

// Get username from JWT
function getUsername() {
    const payload = parseJwt(getJwt());
    return payload ? (payload.sub || payload.username || payload.email) : null;
}

// Get roles from JWT
function getRoles() {
    const payload = parseJwt(getJwt());
    return payload && payload.roles ? payload.roles : [];
}

// Logout handler
function logout() {
    removeJwt();
    window.location.href = '/login';
}

// Update UI based on authentication
function updateAuthUI() {
    const isAuth = isAuthenticated();
    document.querySelectorAll('.jwt-auth').forEach(el => el.style.display = isAuth ? '' : 'none');
    document.querySelectorAll('.jwt-guest').forEach(el => el.style.display = isAuth ? 'none' : '');
    const username = getUsername();
    document.querySelectorAll('.jwt-username').forEach(el => el.textContent = username || '');
}

document.addEventListener('DOMContentLoaded', updateAuthUI);

// Intercept all fetch requests to add JWT token
const originalFetch = window.fetch;
window.fetch = function(...args) {
    let [resource, config] = args;
    
    // Avoid adding token to external requests
    if (typeof resource === 'string' && !resource.startsWith('http')) {
        config = config || {};
        const token = getJwt();
        if (token && isAuthenticated()) {
            config.headers = config.headers || {};
            config.headers['Authorization'] = `Bearer ${token}`;
        }
    }
    
    return originalFetch.apply(this, args);
};