(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    async function loadDetail() {
        var root = document.getElementById("productDetailRoot");
        var container = document.getElementById("productDetailContainer");
        if (!root || !container) return;

        var sku = root.getAttribute("data-sku-code");
        try {
            var res = await Promise.all([
                api.get(urls.API.PRODUCT_BY_SKU(sku), { skipAuth: true }),
                api.get(urls.API.INVENTORY_BY_SKU(sku), { skipAuth: true }).catch(function () {
                    return { skuCode: sku, availableQuantity: 0, inStock: false };
                })
            ]);
            var product = res[0];
            var inv = res[1];
            var maxQty = inv ? inv.availableQuantity : 0;
            var inStock = Boolean(inv && inv.inStock && maxQty > 0);
            var initials = ui.escapeHtml((product.name || "MC").slice(0, 2).toUpperCase());

            var media = product.imageUrl
                ? '<img src="' + ui.escapeHtml(product.imageUrl) + '" alt="' + ui.escapeHtml(product.name) + '" onerror="this.remove()"/>'
                : '<div class="product-thumb-fallback" style="font-size:4rem;">' + initials + '</div>';

            container.innerHTML =
                '<div class="detail-grid">' +
                    '<div class="detail-media">' + media + '</div>' +
                    '<div class="detail-info">' +
                        '<div class="product-cat">' + ui.escapeHtml(window.MC_CONFIG.getCategoryLabel(product.category)) + '</div>' +
                        '<h1>' + ui.escapeHtml(product.name) + '</h1>' +
                        '<div class="product-sku">SKU: ' + ui.escapeHtml(product.skuCode) + '</div>' +
                        '<div class="detail-price">' + ui.formatPrice(product.price) + ' <span>/ ' + ui.escapeHtml(product.unit) + '</span></div>' +
                        '<div style="margin-bottom:14px;">' + ui.stockBadgeHtml(inv) + '</div>' +
                        '<p class="muted">' + ui.escapeHtml(product.description || "Verified pharmacy medicine and healthcare item.") + '</p>' +
                        '<div class="detail-buy-row">' +
                            '<div class="qty-stepper">' +
                                '<button type="button" id="detailQtyMinus">-</button>' +
                                '<input type="number" id="detailQtyInput" value="1" min="1" max="' + Math.max(1, maxQty) + '"/>' +
                                '<button type="button" id="detailQtyPlus">+</button>' +
                            '</div>' +
                            '<button type="button" class="btn btn-primary btn-lg" id="detailAddBtn" ' + (!inStock ? "disabled" : "") + '>' +
                                (inStock ? "Add to Cart" : "Out of Stock") +
                            '</button>' +
                            '<a href="' + urls.PAGES.CART + '" class="btn btn-outline btn-lg">Go to Cart</a>' +
                        '</div>' +
                    '</div>' +
                '</div>';

            var qtyInput = document.getElementById("detailQtyInput");
            document.getElementById("detailQtyMinus").addEventListener("click", function () {
                qtyInput.value = Math.max(1, parseInt(qtyInput.value || 1, 10) - 1);
            });
            document.getElementById("detailQtyPlus").addEventListener("click", function () {
                qtyInput.value = Math.min(Math.max(1, maxQty), parseInt(qtyInput.value || 1, 10) + 1);
            });
            document.getElementById("detailAddBtn").addEventListener("click", function () {
                window.MC_CART.addItem(product, parseInt(qtyInput.value || 1, 10));
            });
        } catch (err) {
            container.innerHTML = '<div class="alert alert-danger">' + ui.escapeHtml(err.message) + '</div>' +
                '<a href="' + urls.PAGES.PRODUCTS + '" class="btn btn-outline">Back to Catalog</a>';
        }
    }

    document.addEventListener("DOMContentLoaded", loadDetail);
})();
