(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var users = [];

    function renderTable() {
        var q = (document.getElementById("adminUserSearch").value || "").trim().toLowerCase();
        var filtered = users.filter(function (u) {
            if (!q) return true;
            return (u.email || "").toLowerCase().indexOf(q) !== -1 ||
                (u.name || "").toLowerCase().indexOf(q) !== -1 ||
                (u.role || "").toLowerCase().indexOf(q) !== -1;
        });
        document.getElementById("adminUserCount").textContent = filtered.length + " user" + (filtered.length === 1 ? "" : "s");
        var tbody = document.getElementById("adminUsersBody");
        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center muted">No matching users.</td></tr>';
            return;
        }
        tbody.innerHTML = filtered.map(function (u) {
            var lockBadge = u.accountLocked
                ? '<span class="badge badge-danger">Locked (L' + (u.lockLevel || 1) + ')</span>'
                : '<span class="badge badge-success">Active</span>';
            var roleBadge = String(u.role).toUpperCase() === "ADMIN"
                ? '<span class="badge badge-info">ADMIN</span>'
                : '<span class="badge badge-neutral">CUSTOMER</span>';
            return (
                '<tr>' +
                    '<td>' + u.id + '</td>' +
                    '<td><strong>' + ui.escapeHtml(u.name) + '</strong></td>' +
                    '<td>' + ui.escapeHtml(u.email) + '</td>' +
                    '<td>' + roleBadge + '</td>' +
                    '<td>' + (u.failedAttempts || 0) + '</td>' +
                    '<td>' + lockBadge + '</td>' +
                    '<td class="muted">' + ui.escapeHtml(ui.formatDate(u.createdAt)) + '</td>' +
                    '<td class="text-right"><div class="table-actions">' +
                        '<button type="button" class="btn btn-outline btn-sm" data-audit="' + ui.escapeHtml(u.email) + '">Audit</button>' +
                        (u.accountLocked ? '<button type="button" class="btn btn-primary btn-sm" data-unlock="' + ui.escapeHtml(u.email) + '">Unlock</button>' : '') +
                    '</div></td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll("[data-audit]").forEach(function (b) {
            b.addEventListener("click", function () { openAudit(b.getAttribute("data-audit")); });
        });
        tbody.querySelectorAll("[data-unlock]").forEach(function (b) {
            b.addEventListener("click", async function () {
                var email = b.getAttribute("data-unlock");
                if (await ui.confirm("Unlock Account", "Unlock " + email + " and reset failed attempts?", "Unlock")) {
                    try {
                        await api.post(urls.API.AUTH_UNLOCK(email));
                        ui.toast("Account unlocked: " + email, "success");
                        loadUsers();
                    } catch (err) {
                        ui.toast(err.message, "error");
                    }
                }
            });
        });
    }

    async function openAudit(email) {
        document.getElementById("auditModalTitle").textContent = "Login Audit — " + email;
        var tbody = document.getElementById("auditModalBody");
        tbody.innerHTML = '<tr><td colspan="4" class="text-center muted">Loading audit history...</td></tr>';
        ui.openModal("auditModal");
        try {
            var resp = await api.get(urls.API.AUTH_AUDIT(email));
            var logs = (resp && resp.data) || [];
            if (!logs.length) {
                tbody.innerHTML = '<tr><td colspan="4" class="text-center muted">No login attempts recorded.</td></tr>';
                return;
            }
            tbody.innerHTML = logs.map(function (l) {
                return '<tr>' +
                    '<td class="muted">' + ui.escapeHtml(ui.formatDate(l.attemptedAt)) + '</td>' +
                    '<td><code>' + ui.escapeHtml(l.ipAddress) + '</code></td>' +
                    '<td>' + (l.success ? '<span class="badge badge-success">SUCCESS</span>' : '<span class="badge badge-danger">FAILED</span>') + '</td>' +
                    '<td>' + ui.escapeHtml(l.failureReason || "-") + '</td>' +
                '</tr>';
            }).join("");
        } catch (err) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-danger">' + ui.escapeHtml(err.message) + '</td></tr>';
        }
    }

    async function loadUsers() {
        var tbody = document.getElementById("adminUsersBody");
        try {
            var resp = await api.get(urls.API.AUTH_USERS);
            users = (resp && resp.data) || [];
            renderTable();
        } catch (err) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center text-danger">' + ui.escapeHtml(err.message) + ' (Sign in as admin@medcart.com)</td></tr>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadUsers();
        document.getElementById("adminUserSearch").addEventListener("input", renderTable);
        document.getElementById("adminUsersRefreshBtn").addEventListener("click", loadUsers);
        document.getElementById("auditModalClose").addEventListener("click", function () { ui.closeModal("auditModal"); });
        document.getElementById("auditModalDoneBtn").addEventListener("click", function () { ui.closeModal("auditModal"); });
    });
})();
