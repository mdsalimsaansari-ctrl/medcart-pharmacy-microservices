(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var auth = window.MC_AUTH;

    async function loadOrders() {
        var authPrompt = document.getElementById("ordersAuthPrompt");
        var tableCard = document.getElementById("ordersTableCard");
        var tbody = document.getElementById("ordersTableBody");

        if (!auth.isAuthenticated()) {
            authPrompt.classList.remove("hidden");
            tableCard.classList.add("hidden");
            return;
        }

        try {
            var orders = await api.get(urls.API.ORDERS);
            if (!orders || !orders.length) {
                tbody.innerHTML = '<tr><td colspan="7" class="text-center muted">No orders placed yet.</td></tr>';
                return;
            }
            orders.sort(function (a, b) { return (b.id || 0) - (a.id || 0); });
            tbody.innerHTML = orders.map(function (o) {
                var itemCount = (o.items || []).reduce(function (s, i) { return s + (i.quantity || 0); }, 0);
                return (
                    '<tr>' +
                        '<td><strong><code>' + ui.escapeHtml(o.orderNumber) + '</code></strong></td>' +
                        '<td>' + ui.escapeHtml(o.customerEmail) + '</td>' +
                        '<td>' + itemCount + ' unit' + (itemCount === 1 ? "" : "s") + '</td>' +
                        '<td><strong>' + ui.formatPrice(o.totalAmount) + '</strong></td>' +
                        '<td><span class="badge badge-success">' + ui.escapeHtml(o.status) + '</span></td>' +
                        '<td class="muted">' + ui.escapeHtml(ui.formatDate(o.createdAt)) + '</td>' +
                        '<td class="text-right"><a class="btn btn-outline btn-sm" href="' + urls.PAGES.ORDER_DETAIL(o.orderNumber) + '">Receipt</a></td>' +
                    '</tr>'
                );
            }).join("");
        } catch (err) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-danger">' + ui.escapeHtml(err.message) + '</td></tr>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadOrders();
        var form = document.getElementById("orderLookupForm");
        if (form) {
            form.addEventListener("submit", function (e) {
                e.preventDefault();
                var no = (document.getElementById("orderLookupInput").value || "").trim().toUpperCase();
                if (no) window.location.href = urls.PAGES.ORDER_DETAIL(no);
            });
        }
    });
})();
