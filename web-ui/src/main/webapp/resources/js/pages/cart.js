(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;
    var cart = window.MC_CART;
    var auth = window.MC_AUTH;

    function render() {
        var items = cart.getItems();
        var container = document.getElementById("cartItemsContainer");
        var clearBtn = document.getElementById("clearCartBtn");
        var placeBtn = document.getElementById("placeOrderBtn");
        var countEl = document.getElementById("summaryItemCount");
        var totalEl = document.getElementById("summaryTotalAmount");
        var emailInput = document.getElementById("checkoutEmailInput");
        var hint = document.getElementById("checkoutAuthHint");

        var user = auth.getUser();
        if (emailInput && !emailInput.value && user && user.email) {
            emailInput.value = user.email;
        }

        if (hint) {
            hint.innerHTML = user
                ? 'Signed in as <strong>' + ui.escapeHtml(user.email) + '</strong>. JWT will be attached automatically.'
                : 'You must <a href="' + urls.PAGES.LOGIN + '?next=/cart">sign in</a> before placing an order (Gateway JWT required).';
        }

        countEl.textContent = String(cart.getTotalCount());
        totalEl.textContent = ui.formatPrice(cart.getTotalAmount());

        if (!items.length) {
            if (clearBtn) clearBtn.classList.add("hidden");
            if (placeBtn) placeBtn.disabled = true;
            container.innerHTML =
                '<div class="empty-state">' +
                    '<h3>Your cart is empty</h3>' +
                    '<p class="muted">Browse our catalog to add medicines and healthcare essentials.</p>' +
                    '<a href="' + urls.PAGES.PRODUCTS + '" class="btn btn-primary">Browse Medicines</a>' +
                '</div>';
            return;
        }

        if (clearBtn) clearBtn.classList.remove("hidden");
        if (placeBtn) placeBtn.disabled = false;

        container.innerHTML = items.map(function (item) {
            var lineTotal = Number(item.price) * item.quantity;
            return (
                '<div class="cart-row">' +
                    '<div class="cart-row-info">' +
                        '<h4><a href="' + urls.PAGES.PRODUCT_DETAIL(item.skuCode) + '">' + ui.escapeHtml(item.name) + '</a></h4>' +
                        '<div class="product-sku">' + ui.escapeHtml(item.skuCode) + ' &middot; ' + ui.formatPrice(item.price) + ' / ' + ui.escapeHtml(item.unit) + '</div>' +
                    '</div>' +
                    '<div class="cart-row-actions">' +
                        '<div class="qty-stepper">' +
                            '<button type="button" data-dec="' + ui.escapeHtml(item.skuCode) + '">-</button>' +
                            '<span>' + item.quantity + '</span>' +
                            '<button type="button" data-inc="' + ui.escapeHtml(item.skuCode) + '">+</button>' +
                        '</div>' +
                        '<strong style="min-width:74px;text-align:right;">' + ui.formatPrice(lineTotal) + '</strong>' +
                        '<button type="button" class="btn btn-ghost btn-sm text-danger" data-rm="' + ui.escapeHtml(item.skuCode) + '">Remove</button>' +
                    '</div>' +
                '</div>'
            );
        }).join("");

        container.querySelectorAll("[data-dec]").forEach(function (b) {
            b.addEventListener("click", function () {
                var sku = b.getAttribute("data-dec");
                var it = cart.getItems().find(function (i) { return i.skuCode === sku; });
                if (it) { cart.updateQty(sku, it.quantity - 1); render(); }
            });
        });
        container.querySelectorAll("[data-inc]").forEach(function (b) {
            b.addEventListener("click", function () {
                var sku = b.getAttribute("data-inc");
                var it = cart.getItems().find(function (i) { return i.skuCode === sku; });
                if (it) { cart.updateQty(sku, it.quantity + 1); render(); }
            });
        });
        container.querySelectorAll("[data-rm]").forEach(function (b) {
            b.addEventListener("click", function () {
                cart.removeItem(b.getAttribute("data-rm"));
                render();
            });
        });
    }

    async function handlePlaceOrder() {
        if (!auth.isAuthenticated()) {
            ui.toast("Please sign in to place an order.", "warning");
            window.location.href = urls.PAGES.LOGIN + "?next=/cart";
            return;
        }
        var items = cart.getItems();
        if (!items.length) return;

        var email = (document.getElementById("checkoutEmailInput").value || "").trim();
        if (!email) {
            ui.toast("Please enter a customer email.", "warning");
            return;
        }

        var btn = document.getElementById("placeOrderBtn");
        btn.disabled = true;
        btn.textContent = "Verifying stock & placing order...";

        try {
            var payload = {
                customerEmail: email,
                items: items.map(function (i) {
                    return { skuCode: i.skuCode, price: Number(i.price), quantity: i.quantity };
                })
            };
            var order = await api.post(urls.API.ORDERS, payload);
            cart.clear();
            render();

            var card = document.getElementById("orderSuccessCard");
            card.classList.remove("hidden");
            card.innerHTML =
                '<h3>Order Confirmed! ' + ui.escapeHtml(order.orderNumber) + '</h3>' +
                '<p>Stock was checked &amp; deducted via <strong>OpenFeign</strong>, order saved in <code>medcart_order</code>, and <code>OrderPlacedEvent</code> published to <strong>Kafka</strong> (<code>pharmacy-order-placed-topic</code>).</p>' +
                '<div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap;margin-top:12px;">' +
                    '<strong>Total: ' + ui.formatPrice(order.totalAmount) + '</strong>' +
                    '<a class="btn btn-primary btn-sm" href="' + urls.PAGES.ORDER_DETAIL(order.orderNumber) + '">View Order Receipt</a>' +
                    '<a class="btn btn-outline btn-sm" href="' + urls.PAGES.ORDERS + '">All Orders</a>' +
                '</div>';
            ui.toast("Order " + order.orderNumber + " placed successfully!", "success");
        } catch (err) {
            ui.toast(err.message, "error", 5000);
        } finally {
            btn.disabled = false;
            btn.textContent = "Place Order";
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        render();
        var clearBtn = document.getElementById("clearCartBtn");
        var placeBtn = document.getElementById("placeOrderBtn");
        if (clearBtn) {
            clearBtn.addEventListener("click", async function () {
                if (await ui.confirm("Clear Cart", "Remove all items from your shopping cart?", "Clear")) {
                    cart.clear();
                    render();
                }
            });
        }
        if (placeBtn) placeBtn.addEventListener("click", handlePlaceOrder);
    });
})();
