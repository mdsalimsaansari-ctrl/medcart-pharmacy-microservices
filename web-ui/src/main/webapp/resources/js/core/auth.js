/**
 * MedCart Authentication & Session Manager (JWT in localStorage)
 */
(function (window) {
    "use strict";

    var KEYS = window.MC_CONFIG.STORAGE_KEYS;

    function decodeJwt(token) {
        try {
            var parts = token.split(".");
            if (parts.length !== 3) return null;
            var base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
            var padded = base64 + "===".slice((base64.length + 3) % 4);
            return JSON.parse(atob(padded));
        } catch (_) {
            return null;
        }
    }

    function saveSession(authDto) {
        if (!authDto || !authDto.token) return;
        localStorage.setItem(KEYS.TOKEN, authDto.token);
        var profile = {
            email: authDto.email,
            role: authDto.role,
            expiresIn: authDto.expiresIn
        };
        localStorage.setItem(KEYS.USER, JSON.stringify(profile));
        syncNavUi();
    }

    function clearSession() {
        localStorage.removeItem(KEYS.TOKEN);
        localStorage.removeItem(KEYS.USER);
        syncNavUi();
    }

    function getToken() {
        var token = localStorage.getItem(KEYS.TOKEN);
        if (!token) return null;
        var payload = decodeJwt(token);
        if (payload && payload.exp && payload.exp * 1000 < Date.now()) {
            clearSession();
            return null;
        }
        return token;
    }

    function getUser() {
        var token = getToken();
        if (!token) return null;
        try {
            var raw = localStorage.getItem(KEYS.USER);
            if (raw) return JSON.parse(raw);
        } catch (_) {
            // fallback to token claims
        }
        var payload = decodeJwt(token);
        return payload ? { email: payload.sub, role: payload.role } : null;
    }

    function isAuthenticated() {
        return Boolean(getToken());
    }

    function isAdmin() {
        var user = getUser();
        return Boolean(user && String(user.role).toUpperCase().indexOf("ADMIN") !== -1);
    }

    async function login(email, password) {
        var resp = await window.MC_API.post(window.MC_URLS.API.AUTH_LOGIN, { email: email, password: password }, { skipAuth: true });
        if (resp && resp.data) {
            saveSession(resp.data);
            return resp.data;
        }
        throw new Error("Unexpected login response from auth-service.");
    }

    async function register(name, email, password) {
        var resp = await window.MC_API.post(window.MC_URLS.API.AUTH_SIGNUP, { name: name, email: email, password: password }, { skipAuth: true });
        if (resp && resp.data) {
            saveSession(resp.data);
            return resp.data;
        }
        throw new Error("Unexpected registration response from auth-service.");
    }

    function logout(redirectHome) {
        clearSession();
        window.MC_UI.toast("Signed out successfully.", "info");
        if (redirectHome !== false) {
            window.location.href = window.MC_URLS.PAGES.HOME;
        }
    }

    function syncNavUi() {
        var user = getUser();
        var guest = document.getElementById("navGuestActions");
        var menu = document.getElementById("navUserMenu");
        var emailEl = document.getElementById("navUserEmail");
        var avatarEl = document.getElementById("navUserAvatar");
        var adminLink = document.getElementById("navAdminLink");

        if (user) {
            if (guest) guest.classList.add("hidden");
            if (menu) menu.classList.remove("hidden");
            if (emailEl) emailEl.textContent = user.email;
            if (avatarEl) avatarEl.textContent = (user.email || "U").charAt(0).toUpperCase();
            if (adminLink) {
                if (isAdmin()) adminLink.classList.remove("hidden");
                else adminLink.classList.add("hidden");
            }
        } else {
            if (guest) guest.classList.remove("hidden");
            if (menu) menu.classList.add("hidden");
            if (adminLink) adminLink.classList.add("hidden");
        }

        // Admin topbar sync
        var adminEmailEl = document.getElementById("adminUserEmail");
        var adminRoleEl = document.getElementById("adminUserRole");
        var adminAvatarEl = document.getElementById("adminAvatar");
        var accessBanner = document.getElementById("adminAccessBanner");
        if (adminEmailEl && adminRoleEl) {
            if (user) {
                adminEmailEl.textContent = user.email;
                adminRoleEl.textContent = user.role || "CUSTOMER";
                if (adminAvatarEl) adminAvatarEl.textContent = (user.email || "A").charAt(0).toUpperCase();
                if (accessBanner) {
                    if (!isAdmin()) {
                        accessBanner.classList.remove("hidden");
                        accessBanner.innerHTML = "Signed in as <strong>" + window.MC_UI.escapeHtml(user.role) +
                            "</strong>. Admin-only security endpoints (Users &amp; Audit) require an <strong>ADMIN</strong> account. " +
                            '<a href="' + window.MC_URLS.PAGES.LOGIN + '">Switch account</a>';
                    } else {
                        accessBanner.classList.add("hidden");
                    }
                }
            } else {
                adminEmailEl.textContent = "Guest";
                adminRoleEl.textContent = "NOT SIGNED IN";
                if (accessBanner) {
                    accessBanner.classList.remove("hidden");
                    accessBanner.innerHTML = 'You are not signed in. Please <a href="' + window.MC_URLS.PAGES.LOGIN +
                        '?next=/admin">sign in with Admin credentials</a> to manage products, inventory, orders, and users.';
                }
            }
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        syncNavUi();
        var navLogout = document.getElementById("navLogoutBtn");
        var adminLogout = document.getElementById("adminLogoutBtn");
        if (navLogout) navLogout.addEventListener("click", function () { logout(true); });
        if (adminLogout) adminLogout.addEventListener("click", function () { logout(true); });
    });

    window.MC_AUTH = {
        getToken: getToken,
        getUser: getUser,
        isAuthenticated: isAuthenticated,
        isAdmin: isAdmin,
        login: login,
        register: register,
        logout: logout,
        saveSession: saveSession,
        clearSession: clearSession,
        syncNavUi: syncNavUi
    };
})(window);
