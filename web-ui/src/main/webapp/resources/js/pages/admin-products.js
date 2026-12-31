(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var products = [];

    function populateCategories() {
        var sel = document.getElementById("prodCategory");
        sel.innerHTML = window.MC_CONFIG.CATEGORIES.map(function (c) {
            return '<option value="' + ui.escapeHtml(c.code) + '">' + ui.escapeHtml(c.label) + '</option>';
        }).join("");
    }

    function renderTable() {
        var q = (document.getElementById("adminProdSearch").value || "").trim().toLowerCase();
        var filtered = products.filter(function (p) {
            if (!q) return true;
            return (p.name || "").toLowerCase().indexOf(q) !== -1 ||
                (p.skuCode || "").toLowerCase().indexOf(q) !== -1 ||
                (p.category || "").toLowerCase().indexOf(q) !== -1;
        });
        document.getElementById("adminProdCount").textContent = filtered.length + " product" + (filtered.length === 1 ? "" : "s");
        var tbody = document.getElementById("adminProductsBody");
        if (!filtered.length) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center muted">No matching products.</td></tr>';
            return;
        }
        tbody.innerHTML = filtered.map(function (p) {
            return (
                '<tr>' +
                    '<td>' + p.id + '</td>' +
                    '<td><code>' + ui.escapeHtml(p.skuCode) + '</code></td>' +
                    '<td><strong>' + ui.escapeHtml(p.name) + '</strong></td>' +
                    '<td>' + ui.escapeHtml(window.MC_CONFIG.getCategoryLabel(p.category)) + '</td>' +
                    '<td>' + ui.formatPrice(p.price) + '</td>' +
                    '<td>' + ui.escapeHtml(p.unit) + '</td>' +
                    '<td>' + (p.active ? '<span class="badge badge-success">Active</span>' : '<span class="badge badge-neutral">Inactive</span>') + '</td>' +
                    '<td class="text-right"><div class="table-actions">' +
                        '<button type="button" class="btn btn-outline btn-sm" data-edit="' + p.id + '">Edit</button>' +
                        '<button type="button" class="btn btn-danger btn-sm" data-del="' + p.id + '">Delete</button>' +
                    '</div></td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll("[data-edit]").forEach(function (b) {
            b.addEventListener("click", function () {
                var item = products.find(function (p) { return String(p.id) === b.getAttribute("data-edit"); });
                if (item) openForm(item);
            });
        });
        tbody.querySelectorAll("[data-del]").forEach(function (b) {
            b.addEventListener("click", async function () {
                var id = b.getAttribute("data-del");
                var item = products.find(function (p) { return String(p.id) === id; });
                if (await ui.confirm("Delete Product", "Delete '" + (item ? item.name : id) + "' permanently?", "Delete")) {
                    try {
                        await api.del(urls.API.PRODUCT_BY_ID(id));
                        ui.toast("Product deleted.", "success");
                        loadProducts();
                    } catch (err) {
                        ui.toast(err.message, "error");
                    }
                }
            });
        });
    }

    function openForm(item) {
        document.getElementById("productModalTitle").textContent = item ? "Edit Medicine #" + item.id : "Add Medicine";
        document.getElementById("prodId").value = item ? item.id : "";
        document.getElementById("prodSku").value = item ? item.skuCode : "";
        document.getElementById("prodName").value = item ? item.name : "";
        document.getElementById("prodCategory").value = item ? item.category : window.MC_CONFIG.CATEGORIES[0].code;
        document.getElementById("prodPrice").value = item ? item.price : "";
        document.getElementById("prodUnit").value = item ? item.unit : "strip";
        document.getElementById("prodImage").value = item ? (item.imageUrl || "") : "";
        document.getElementById("prodDescription").value = item ? (item.description || "") : "";
        document.getElementById("prodActive").checked = item ? Boolean(item.active) : true;
        ui.openModal("productModal");
    }

    async function loadProducts() {
        try {
            products = await api.get(urls.API.PRODUCTS, { skipAuth: true }) || [];
            renderTable();
        } catch (err) {
            document.getElementById("adminProductsBody").innerHTML =
                '<tr><td colspan="8" class="text-center text-danger">' + ui.escapeHtml(err.message) + '</td></tr>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        populateCategories();
        loadProducts();
        document.getElementById("addProductBtn").addEventListener("click", function () { openForm(null); });
        document.getElementById("adminProdSearch").addEventListener("input", renderTable);
        document.getElementById("productModalClose").addEventListener("click", function () { ui.closeModal("productModal"); });
        document.getElementById("productModalCancel").addEventListener("click", function () { ui.closeModal("productModal"); });

        document.getElementById("productForm").addEventListener("submit", async function (e) {
            e.preventDefault();
            var id = document.getElementById("prodId").value;
            var payload = {
                skuCode: document.getElementById("prodSku").value.trim(),
                name: document.getElementById("prodName").value.trim(),
                category: document.getElementById("prodCategory").value,
                price: Number(document.getElementById("prodPrice").value),
                unit: document.getElementById("prodUnit").value.trim(),
                imageUrl: document.getElementById("prodImage").value.trim() || null,
                description: document.getElementById("prodDescription").value.trim() || null,
                active: document.getElementById("prodActive").checked
            };
            try {
                if (id) {
                    await api.put(urls.API.PRODUCT_BY_ID(id), payload);
                    ui.toast("Product updated.", "success");
                } else {
                    await api.post(urls.API.PRODUCTS, payload);
                    ui.toast("Product created.", "success");
                }
                ui.closeModal("productModal");
                loadProducts();
            } catch (err) {
                ui.toast(err.message, "error", 5000);
            }
        });
    });
})();
