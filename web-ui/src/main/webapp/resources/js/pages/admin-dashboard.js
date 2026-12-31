(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    async function loadDashboard() {
        var [productsRes, invRes, ordersRes, usersRes] = await Promise.allSettled([
            api.get(urls.API.PRODUCTS, { skipAuth: true }),
            api.get(urls.API.INVENTORY_ALL, { skipAuth: true }),
            api.get(urls.API.ORDERS),
            api.get(urls.API.AUTH_USERS)
        ]);

        var products = productsRes.status === "fulfilled" ? (productsRes.value || []) : [];
        var inventory = invRes.status === "fulfilled" ? (invRes.value || []) : [];
        var orders = ordersRes.status === "fulfilled" ? (ordersRes.value || []) : null;
        var users = usersRes.status === "fulfilled" && usersRes.value && usersRes.value.data ? usersRes.value.data : null;

        document.getElementById("kpiProducts").textContent = String(products.length);

        var totalUnits = inventory.reduce(function (s, i) { return s + (i.availableQuantity || 0); }, 0);
        var lowItems = inventory.filter(function (i) { return (i.availableQuantity || 0) <= window.MC_CONFIG.LOW_STOCK_THRESHOLD; });
        document.getElementById("kpiStockUnits").textContent = String(totalUnits);
        document.getElementById("kpiLowStockSub").textContent = lowItems.length + " low / out of stock";

        if (orders !== null) {
            var revenue = orders.reduce(function (s, o) { return s + Number(o.totalAmount || 0); }, 0);
            document.getElementById("kpiOrders").textContent = String(orders.length);
            document.getElementById("kpiRevenue").textContent = ui.formatPrice(revenue);
        } else {
            document.getElementById("kpiOrders").textContent = "JWT";
            document.getElementById("kpiRevenue").textContent = "--";
        }

        document.getElementById("kpiUsers").textContent = users !== null ? String(users.length) : "ADMIN";

        // Recent orders table
        var ordersBody = document.getElementById("dashRecentOrdersBody");
        if (orders === null) {
            ordersBody.innerHTML = '<tr><td colspan="4" class="text-center muted">Sign in to view orders.</td></tr>';
        } else if (!orders.length) {
            ordersBody.innerHTML = '<tr><td colspan="4" class="text-center muted">No orders yet.</td></tr>';
        } else {
            orders.sort(function (a, b) { return (b.id || 0) - (a.id || 0); });
            ordersBody.innerHTML = orders.slice(0, 6).map(function (o) {
                return '<tr><td><code>' + ui.escapeHtml(o.orderNumber) + '</code></td>' +
                    '<td>' + ui.escapeHtml(o.customerEmail) + '</td>' +
                    '<td><strong>' + ui.formatPrice(o.totalAmount) + '</strong></td>' +
                    '<td><span class="badge badge-success">' + ui.escapeHtml(o.status) + '</span></td></tr>';
            }).join("");
        }

        // Low stock table
        var lowBody = document.getElementById("dashLowStockBody");
        if (!lowItems.length) {
            lowBody.innerHTML = '<tr><td colspan="3" class="text-center text-success">All SKUs healthy!</td></tr>';
        } else {
            lowBody.innerHTML = lowItems.map(function (i) {
                return '<tr><td><code>' + ui.escapeHtml(i.skuCode) + '</code></td>' +
                    '<td><strong>' + i.availableQuantity + '</strong></td>' +
                    '<td>' + ui.stockBadgeHtml(i) + '</td></tr>';
            }).join("");
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadDashboard();
        var btn = document.getElementById("dashRefreshBtn");
        if (btn) btn.addEventListener("click", loadDashboard);
    });
})();
