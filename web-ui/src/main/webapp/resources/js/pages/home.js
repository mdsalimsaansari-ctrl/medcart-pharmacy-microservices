(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    function buildProductCard(product, inv) {
        var inStock = inv ? (inv.inStock && inv.availableQuantity > 0) : true;
        var initials = ui.escapeHtml((product.name || "MC").slice(0, 2).toUpperCase());
        var media = product.imageUrl
            ? '<img src="' + ui.escapeHtml(product.imageUrl) + '" alt="' + ui.escapeHtml(product.name) + '" loading="lazy" onerror="this.remove()"/>'
            : '<div class="product-thumb-fallback">' + initials + '</div>';

        return (
            '<article class="product-card">' +
                '<a class="product-thumb" href="' + urls.PAGES.PRODUCT_DETAIL(product.skuCode) + '">' +
                    media +
                    '<div class="stock-corner">' + ui.stockBadgeHtml(inv) + '</div>' +
                '</a>' +
                '<div class="product-body">' +
                    '<div class="product-cat">' + ui.escapeHtml(window.MC_CONFIG.getCategoryLabel(product.category)) + '</div>' +
                    '<a class="product-title" href="' + urls.PAGES.PRODUCT_DETAIL(product.skuCode) + '">' + ui.escapeHtml(product.name) + '</a>' +
                    '<div class="product-sku">' + ui.escapeHtml(product.skuCode) + '</div>' +
                    '<div class="product-footer">' +
                        '<div class="product-price"><strong>' + ui.formatPrice(product.price) + '</strong> <span>/ ' + ui.escapeHtml(product.unit) + '</span></div>' +
                        '<button type="button" class="btn btn-primary btn-sm" data-add-sku="' + ui.escapeHtml(product.skuCode) + '" ' + (!inStock ? "disabled" : "") + '>' +
                            (inStock ? "+ Add" : "Out") +
                        '</button>' +
                    '</div>' +
                '</div>' +
            '</article>'
        );
    }

    function renderCategories() {
        var el = document.getElementById("homeCategoryGrid");
        if (!el) return;
        el.innerHTML = window.MC_CONFIG.CATEGORIES.map(function (c) {
            return (
                '<a class="category-tile" href="' + urls.PAGES.PRODUCTS + '?category=' + encodeURIComponent(c.code) + '">' +
                    '<span class="category-ico">' + ui.escapeHtml(c.short) + '</span>' +
                    '<strong>' + ui.escapeHtml(c.label) + '</strong>' +
                    '<span>Browse department &rarr;</span>' +
                '</a>'
            );
        }).join("");
    }

    async function loadFeatured() {
        var grid = document.getElementById("homeFeaturedGrid");
        if (!grid) return;
        try {
            var results = await Promise.all([
                api.get(urls.API.PRODUCTS, { skipAuth: true }),
                api.get(urls.API.INVENTORY_ALL, { skipAuth: true }).catch(function () { return []; })
            ]);
            var products = (results[0] || []).filter(function (p) { return p.active !== false; }).slice(0, 8);
            var invMap = {};
            (results[1] || []).forEach(function (i) { invMap[i.skuCode] = i; });

            if (!products.length) {
                grid.innerHTML = '<div class="empty-state"><h3>No products yet</h3><p class="muted">Add products in the Admin Console to get started.</p></div>';
                return;
            }

            grid.innerHTML = products.map(function (p) { return buildProductCard(p, invMap[p.skuCode]); }).join("");
            grid.querySelectorAll("[data-add-sku]").forEach(function (btn) {
                btn.addEventListener("click", function () {
                    var sku = btn.getAttribute("data-add-sku");
                    var product = products.find(function (p) { return p.skuCode === sku; });
                    if (product) window.MC_CART.addItem(product, 1);
                });
            });
        } catch (err) {
            grid.innerHTML = '<div class="alert alert-danger" style="grid-column:1/-1;">' + ui.escapeHtml(err.message) + '</div>';
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        renderCategories();
        loadFeatured();
    });
})();
