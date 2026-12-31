/**
 * MedCart Client-Side Shopping Cart (localStorage)
 */
(function (window) {
    "use strict";

    var KEY = window.MC_CONFIG.STORAGE_KEYS.CART;

    function load() {
        try {
            var raw = localStorage.getItem(KEY);
            return raw ? JSON.parse(raw) : [];
        } catch (_) {
            return [];
        }
    }

    function save(items) {
        localStorage.setItem(KEY, JSON.stringify(items));
        syncBadge();
    }

    function addItem(product, qty) {
        var amount = Math.max(1, parseInt(qty || 1, 10));
        var items = load();
        var existing = items.find(function (i) { return i.skuCode === product.skuCode; });
        if (existing) {
            existing.quantity += amount;
            existing.price = Number(product.price);
        } else {
            items.push({
                skuCode: product.skuCode,
                name: product.name,
                price: Number(product.price),
                unit: product.unit || "unit",
                imageUrl: product.imageUrl || "",
                quantity: amount
            });
        }
        save(items);
        window.MC_UI.toast("Added " + amount + " × " + product.name + " to cart", "success");
    }

    function updateQty(skuCode, qty) {
        var items = load();
        var next = parseInt(qty, 10);
        if (isNaN(next) || next <= 0) {
            removeItem(skuCode);
            return;
        }
        items.forEach(function (i) {
            if (i.skuCode === skuCode) i.quantity = next;
        });
        save(items);
    }

    function removeItem(skuCode) {
        var items = load().filter(function (i) { return i.skuCode !== skuCode; });
        save(items);
    }

    function clear() {
        save([]);
    }

    function getTotalCount() {
        return load().reduce(function (sum, i) { return sum + (i.quantity || 0); }, 0);
    }

    function getTotalAmount() {
        return load().reduce(function (sum, i) { return sum + (Number(i.price) * i.quantity); }, 0);
    }

    function syncBadge() {
        var badge = document.getElementById("navCartCount");
        if (badge) badge.textContent = String(getTotalCount());
    }

    document.addEventListener("DOMContentLoaded", syncBadge);

    window.MC_CART = {
        getItems: load,
        addItem: addItem,
        updateQty: updateQty,
        removeItem: removeItem,
        clear: clear,
        getTotalCount: getTotalCount,
        getTotalAmount: getTotalAmount,
        syncBadge: syncBadge
    };
})(window);
