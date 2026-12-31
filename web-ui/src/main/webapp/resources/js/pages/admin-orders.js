(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var orders = [];

    function renderTable() {
        var q = (document.getElementById("adminOrderSearch").value || "").trim().toLowerCase();
        var filtered = orders.filter(function (o) {
            if (!q) return true;
            return (o.orderNumber || "").toLowerCase().indexOf(q) !== -1 ||
                (o.customerEmail || "").toLowerCase().indexOf(q) !== -1;
        });
        document.getElementById("adminOrderCount").textContent = filtered.length + " order" + (filtered.length === 1 ? "" : "s");
        var tbody = document.getElementById("adminOrdersBody");
        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center muted">No orders found.</td></tr>';
            return;
        }
        tbody.innerHTML = filtered.map(function (o) {
            var units = (o.items || []).reduce(function (s, i) { return s + (i.quantity || 0); }, 0);
            return (
                '<tr>' +
                    '<td><code>' + ui.escapeHtml(o.orderNumber) + '</code></td>' +
                    '<td>' + ui.escapeHtml(o.customerEmail) + '</td>' +
                    '<td>' + units + '</td>' +
                    '<td><strong>' + ui.formatPrice(o.totalAmount) + '</strong></td>' +
                    '<td><span class="badge badge-success">' + ui.escapeHtml(o.status) + '</span></td>' +
                    '<td class="muted">' + ui.escapeHtml(ui.formatDate(o.createdAt)) + '</td>' +
                    '<td class="text-right"><button type="button" class="btn btn-outline btn-sm" data-inspect="' + ui.escapeHtml(o.orderNumber) + '">Inspect</button></td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll("[data-inspect]").forEach(function (b) {
            b.addEventListener("click", function () {
                var o = orders.find(function (x) { return x.orderNumber === b.getAttribute("data-inspect"); });
                if (!o) return;
                document.getElementById("orderInspectTitle").textContent = "Order " + o.orderNumber;
                var rows = (o.items || []).map(function (i) {
                    return '<tr><td><code>' + ui.escapeHtml(i.skuCode) + '</code></td><td>' + ui.formatPrice(i.price) +
                        '</td><td>' + i.quantity + '</td><td class="text-right"><strong>' + ui.formatPrice(i.subtotal) + '</strong></td></tr>';
                }).join("");
                document.getElementById("orderInspectBody").innerHTML =
                    '<p class="muted">Customer: <strong>' + ui.escapeHtml(o.customerEmail) + '</strong> &middot; Status: <strong>' + ui.escapeHtml(o.status) + '</strong></p>' +
                    '<table class="data-table"><thead><tr><th>SKU</th><th>Price</th><th>Qty</th><th class="text-right">Subtotal</th></tr></thead><tbody>' + rows + '</tbody></table>' +
                    '<div class="receipt-total-bar"><span>Total</span><span>' + ui.formatPrice(o.totalAmount) + '</span></div>';
                ui.openModal("orderInspectModal");
            });
        });
    }

    async function loadOrders() {
        try {
            orders = (await api.get(urls.API.ORDERS)) || [];
            orders.sort(function (a, b) { return (b.id || 0) - (a.id || 0); });
            renderTable();
        } catch (err) {
            document.getElementById("adminOrdersBody").innerHTML =
                '<tr><td colspan="7" class="text-center text-danger">' + ui.escapeHtml(err.message) + '</td></tr>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadOrders();
        document.getElementById("adminOrderSearch").addEventListener("input", renderTable);
        document.getElementById("adminOrdersRefreshBtn").addEventListener("click", loadOrders);
        document.getElementById("orderInspectClose").addEventListener("click", function () { ui.closeModal("orderInspectModal"); });
        document.getElementById("orderInspectDoneBtn").addEventListener("click", function () { ui.closeModal("orderInspectModal"); });
    });
})();
