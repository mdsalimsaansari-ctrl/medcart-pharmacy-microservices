(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var inventory = [];

    function renderTable() {
        var q = (document.getElementById("adminInvSearch").value || "").trim().toLowerCase();
        var filtered = inventory.filter(function (i) {
            return !q || (i.skuCode || "").toLowerCase().indexOf(q) !== -1;
        });
        document.getElementById("adminInvCount").textContent = filtered.length + " SKU" + (filtered.length === 1 ? "" : "s");
        var tbody = document.getElementById("adminInventoryBody");
        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center muted">No inventory records found.</td></tr>';
            return;
        }
        tbody.innerHTML = filtered.map(function (inv) {
            return (
                '<tr>' +
                    '<td><code>' + ui.escapeHtml(inv.skuCode) + '</code></td>' +
                    '<td><strong>' + inv.availableQuantity + '</strong></td>' +
                    '<td>' + ui.stockBadgeHtml(inv) + '</td>' +
                    '<td class="text-right"><div class="table-actions">' +
                        '<button type="button" class="btn btn-outline btn-sm" data-set="' + ui.escapeHtml(inv.skuCode) + '" data-qty="' + inv.availableQuantity + '">Set Stock</button>' +
                        '<button type="button" class="btn btn-ghost btn-sm" data-deduct="' + ui.escapeHtml(inv.skuCode) + '">Deduct</button>' +
                    '</div></td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll("[data-set]").forEach(function (b) {
            b.addEventListener("click", function () {
                openStockModal("set", b.getAttribute("data-set"), b.getAttribute("data-qty"));
            });
        });
        tbody.querySelectorAll("[data-deduct]").forEach(function (b) {
            b.addEventListener("click", function () {
                openStockModal("deduct", b.getAttribute("data-deduct"), 1);
            });
        });
    }

    function openStockModal(mode, sku, qty) {
        document.getElementById("stockMode").value = mode;
        var isDeduct = mode === "deduct";
        document.getElementById("stockModalTitle").textContent = isDeduct ? "Deduct Stock" : (sku ? "Update Stock" : "Set New SKU Stock");
        document.getElementById("stockQtyLabel").textContent = isDeduct ? "Quantity to Deduct *" : "New Total Quantity *";
        document.getElementById("stockSkuInput").value = sku || "";
        document.getElementById("stockSkuInput").readOnly = Boolean(sku);
        document.getElementById("stockQtyInput").value = qty !== undefined ? qty : 0;
        document.getElementById("stockQtyInput").min = isDeduct ? 1 : 0;
        ui.openModal("stockModal");
    }

    async function loadInventory() {
        try {
            inventory = await api.get(urls.API.INVENTORY_ALL, { skipAuth: true }) || [];
            renderTable();
        } catch (err) {
            document.getElementById("adminInventoryBody").innerHTML =
                '<tr><td colspan="4" class="text-center text-danger">' + ui.escapeHtml(err.message) + '</td></tr>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        loadInventory();
        document.getElementById("adminInvSearch").addEventListener("input", renderTable);
        document.getElementById("addStockSkuBtn").addEventListener("click", function () { openStockModal("set", "", 50); });
        document.getElementById("stockModalClose").addEventListener("click", function () { ui.closeModal("stockModal"); });
        document.getElementById("stockModalCancel").addEventListener("click", function () { ui.closeModal("stockModal"); });

        document.getElementById("stockForm").addEventListener("submit", async function (e) {
            e.preventDefault();
            var mode = document.getElementById("stockMode").value;
            var sku = document.getElementById("stockSkuInput").value.trim();
            var qty = parseInt(document.getElementById("stockQtyInput").value, 10);
            try {
                if (mode === "deduct") {
                    await api.post(urls.API.INVENTORY_DEDUCT(sku), { quantity: qty });
                    ui.toast("Deducted " + qty + " units from " + sku + ".", "success");
                } else {
                    await api.put(urls.API.INVENTORY_UPDATE(sku), { quantity: qty });
                    ui.toast("Stock updated for " + sku + " → " + qty + ".", "success");
                }
                ui.closeModal("stockModal");
                loadInventory();
            } catch (err) {
                ui.toast(err.message, "error", 5000);
            }
        });
    });
})();
