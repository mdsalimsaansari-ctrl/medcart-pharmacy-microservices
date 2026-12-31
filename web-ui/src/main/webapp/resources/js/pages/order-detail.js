(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    async function loadReceipt() {
        var root = document.getElementById("orderDetailRoot");
        var container = document.getElementById("orderDetailContainer");
        var orderNo = root ? root.getAttribute("data-order-number") : "";
        if (!window.MC_AUTH.isAuthenticated()) {
            container.innerHTML = '<div class="empty-state"><h3>Sign in required</h3><p class="muted">Please sign in to inspect order receipts.</p><a class="btn btn-primary" href="' + urls.PAGES.LOGIN + '?next=/orders/' + encodeURIComponent(orderNo) + '">Sign In</a></div>';
            return;
        }
        try {
            var o = await api.get(urls.API.ORDER_BY_NUMBER(orderNo));
            var rows = (o.items || []).map(function (item) {
                return (
                    '<tr>' +
                        '<td><code>' + ui.escapeHtml(item.skuCode) + '</code></td>' +
                        '<td>' + ui.formatPrice(item.price) + '</td>' +
                        '<td>' + item.quantity + '</td>' +
                        '<td class="text-right"><strong>' + ui.formatPrice(item.subtotal) + '</strong></td>' +
                    '</tr>'
                );
            }).join("");

            container.innerHTML =
                '<div class="receipt-header">' +
                    '<div>' +
                        '<h1>Order ' + ui.escapeHtml(o.orderNumber) + '</h1>' +
                        '<p class="muted">Customer: <strong>' + ui.escapeHtml(o.customerEmail) + '</strong> &middot; Placed ' + ui.escapeHtml(ui.formatDate(o.createdAt)) + '</p>' +
                    '</div>' +
                    '<span class="badge badge-success" style="font-size:0.86rem;padding:6px 14px;">' + ui.escapeHtml(o.status) + '</span>' +
                '</div>' +
                '<div class="table-responsive">' +
                    '<table class="data-table">' +
                        '<thead><tr><th>SKU Code</th><th>Unit Price</th><th>Qty</th><th class="text-right">Subtotal</th></tr></thead>' +
                        '<tbody>' + rows + '</tbody>' +
                    '</table>' +
                '</div>' +
                '<div class="receipt-total-bar"><span>Total Paid</span><span>' + ui.formatPrice(o.totalAmount) + '</span></div>' +
                '<div style="margin-top:20px;display:flex;gap:10px;">' +
                    '<a class="btn btn-outline btn-sm" href="' + urls.PAGES.ORDERS + '">&larr; Back to Orders</a>' +
                    '<a class="btn btn-primary btn-sm" href="' + urls.PAGES.PRODUCTS + '">Order More Medicines</a>' +
                '</div>';
        } catch (err) {
            container.innerHTML = '<div class="alert alert-danger">' + ui.escapeHtml(err.message) + '</div>' +
                '<a class="btn btn-outline btn-sm" href="' + urls.PAGES.ORDERS + '">&larr; Back to Orders</a>';
        }
    }

    document.addEventListener("DOMContentLoaded", loadReceipt);
})();
