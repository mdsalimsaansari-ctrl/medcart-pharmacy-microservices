(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    var allProducts = [];
    var invMap = {};
    var selectedCategory = ui.getQueryParam("category") || "ALL";
    var searchKeyword = ui.getQueryParam("keyword") || "";

    function renderCategoryPills() {
        var wrap = document.getElementById("catalogCategoryPills");
        if (!wrap) return;
        var pills = [{ code: "ALL", label: "All Departments" }].concat(window.MC_CONFIG.CATEGORIES);
        wrap.innerHTML = pills.map(function (c) {
            var active = c.code === selectedCategory ? " active" : "";
            return '<button type="button" class="pill-btn' + active + '" data-cat="' + ui.escapeHtml(c.code) + '">' + ui.escapeHtml(c.label) + '</button>';
        }).join("");

        wrap.querySelectorAll(".pill-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                selectedCategory = btn.getAttribute("data-cat");
                renderCategoryPills();
                renderGrid();
            });
        });
    }

    function renderGrid() {
        var grid = document.getElementById("catalogProductGrid");
        var countEl = document.getElementById("catalogResultCount");
        var sort = (document.getElementById("catalogSortSelect") || {}).value || "featured";
        var q = searchKeyword.trim().toLowerCase();

        var filtered = allProducts.filter(function (p) {
            if (selectedCategory !== "ALL" && p.category !== selectedCategory) return false;
            if (!q) return true;
            return (p.name || "").toLowerCase().indexOf(q) !== -1 ||
                (p.skuCode || "").toLowerCase().indexOf(q) !== -1 ||
                (p.description || "").toLowerCase().indexOf(q) !== -1;
        });

        if (sort === "price_asc") filtered.sort(function (a, b) { return Number(a.price) - Number(b.price); });
        if (sort === "price_desc") filtered.sort(function (a, b) { return Number(b.price) - Number(a.price); });
        if (sort === "name_asc") filtered.sort(function (a, b) { return (a.name || "").localeCompare(b.name || ""); });

        if (countEl) countEl.textContent = filtered.length + " product" + (filtered.length === 1 ? "" : "s");

        if (!filtered.length) {
            grid.innerHTML = '<div class="empty-state"><h3>No matching medicines</h3><p class="muted">Try clearing your search or choosing a different category.</p></div>';
            return;
        }

        grid.innerHTML = filtered.map(function (p) {
            var inv = invMap[p.skuCode];
            var inStock = inv ? (inv.inStock && inv.availableQuantity > 0) : false;
            var initials = ui.escapeHtml((p.name || "MC").slice(0, 2).toUpperCase());
            var media = p.imageUrl
                ? '<img src="' + ui.escapeHtml(p.imageUrl) + '" alt="' + ui.escapeHtml(p.name) + '" loading="lazy" onerror="this.remove()"/>'
                : '<div class="product-thumb-fallback">' + initials + '</div>';

            return (
                '<article class="product-card">' +
                    '<a class="product-thumb" href="' + urls.PAGES.PRODUCT_DETAIL(p.skuCode) + '">' +
                        media +
                        '<div class="stock-corner">' + ui.stockBadgeHtml(inv) + '</div>' +
                    '</a>' +
                    '<div class="product-body">' +
                        '<div class="product-cat">' + ui.escapeHtml(window.MC_CONFIG.getCategoryLabel(p.category)) + '</div>' +
                        '<a class="product-title" href="' + urls.PAGES.PRODUCT_DETAIL(p.skuCode) + '">' + ui.escapeHtml(p.name) + '</a>' +
                        '<div class="product-sku">' + ui.escapeHtml(p.skuCode) + '</div>' +
                        '<div class="product-footer">' +
                            '<div class="product-price"><strong>' + ui.formatPrice(p.price) + '</strong> <span>/ ' + ui.escapeHtml(p.unit) + '</span></div>' +
                            '<button type="button" class="btn btn-primary btn-sm" data-add-sku="' + ui.escapeHtml(p.skuCode) + '" ' + (!inStock ? "disabled" : "") + '>' +
                                (inStock ? "+ Add" : "Out") +
                            '</button>' +
                        '</div>' +
                    '</div>' +
                '</article>'
            );
        }).join("");

        grid.querySelectorAll("[data-add-sku]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var sku = btn.getAttribute("data-add-sku");
                var product = allProducts.find(function (p) { return p.skuCode === sku; });
                if (product) window.MC_CART.addItem(product, 1);
            });
        });
    }

    async function init() {
        var searchInput = document.getElementById("catalogSearchInput");
        var globalInput = document.getElementById("globalSearchInput");
        var sortSelect = document.getElementById("catalogSortSelect");
        var resetBtn = document.getElementById("catalogResetBtn");

        if (searchInput) searchInput.value = searchKeyword;
        if (globalInput && searchKeyword) globalInput.value = searchKeyword;

        renderCategoryPills();

        try {
            var res = await Promise.all([
                api.get(urls.API.PRODUCTS, { skipAuth: true }),
                api.get(urls.API.INVENTORY_ALL, { skipAuth: true }).catch(function () { return []; })
            ]);
            allProducts = (res[0] || []).filter(function (p) { return p.active !== false; });
            (res[1] || []).forEach(function (i) { invMap[i.skuCode] = i; });
            renderGrid();
        } catch (err) {
            document.getElementById("catalogProductGrid").innerHTML =
                '<div class="alert alert-danger" style="grid-column:1/-1;">' + ui.escapeHtml(err.message) + '</div>';
        }

        if (searchInput) {
            searchInput.addEventListener("input", function () {
                searchKeyword = searchInput.value;
                renderGrid();
            });
        }
        if (sortSelect) sortSelect.addEventListener("change", renderGrid);
        if (resetBtn) {
            resetBtn.addEventListener("click", function () {
                selectedCategory = "ALL";
                searchKeyword = "";
                if (searchInput) searchInput.value = "";
                if (sortSelect) sortSelect.value = "featured";
                renderCategoryPills();
                renderGrid();
            });
        }
    }

    document.addEventListener("DOMContentLoaded", init);
})();
