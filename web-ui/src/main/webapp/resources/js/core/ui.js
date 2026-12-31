/**
 * MedCart Reusable UI Utilities (Toasts, Confirm Modal, Formatting, XSS Escaping)
 */
(function (window) {
    "use strict";

    var confirmResolver = null;

    function escapeHtml(value) {
        if (value === null || value === undefined) return "";
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function formatPrice(value) {
        var num = Number(value || 0);
        return (window.MC_CONFIG ? window.MC_CONFIG.CURRENCY : "$") + num.toFixed(2);
    }

    function formatDate(isoStr) {
        if (!isoStr) return "-";
        var d = new Date(isoStr);
        if (isNaN(d.getTime())) return String(isoStr);
        return d.toLocaleString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    function toast(message, type, durationMs) {
        var container = document.getElementById("toastContainer");
        if (!container) return;
        var el = document.createElement("div");
        el.className = "toast toast-" + (type || "info");
        el.textContent = message;
        container.appendChild(el);
        setTimeout(function () {
            if (el.parentNode) el.parentNode.removeChild(el);
        }, durationMs || 3400);
    }

    function openModal(id) {
        var el = document.getElementById(id);
        if (el) el.classList.remove("hidden");
    }

    function closeModal(id) {
        var el = document.getElementById(id);
        if (el) el.classList.add("hidden");
    }

    function confirm(title, message, okLabel) {
        return new Promise(function (resolve) {
            confirmResolver = resolve;
            var titleEl = document.getElementById("confirmModalTitle");
            var msgEl = document.getElementById("confirmModalMessage");
            var okBtn = document.getElementById("confirmModalOk");
            if (titleEl) titleEl.textContent = title || "Confirm Action";
            if (msgEl) msgEl.textContent = message || "Are you sure?";
            if (okBtn) okBtn.textContent = okLabel || "Confirm";
            openModal("confirmModal");
        });
    }

    function resolveConfirm(result) {
        closeModal("confirmModal");
        if (confirmResolver) {
            var fn = confirmResolver;
            confirmResolver = null;
            fn(result);
        }
    }

    function stockBadgeHtml(inv) {
        var qty = inv && typeof inv.availableQuantity === "number" ? inv.availableQuantity : 0;
        var inStock = inv ? Boolean(inv.inStock) && qty > 0 : false;
        var low = window.MC_CONFIG.LOW_STOCK_THRESHOLD;
        if (!inStock || qty <= 0) {
            return '<span class="badge badge-danger">Out of Stock</span>';
        }
        if (qty <= low) {
            return '<span class="badge badge-warning">Low Stock (' + qty + ')</span>';
        }
        return '<span class="badge badge-success">In Stock (' + qty + ')</span>';
    }

    function getQueryParam(key) {
        var params = new URLSearchParams(window.location.search);
        return params.get(key);
    }

    document.addEventListener("DOMContentLoaded", function () {
        var cancelBtn = document.getElementById("confirmModalCancel");
        var closeBtn = document.getElementById("confirmModalClose");
        var okBtn = document.getElementById("confirmModalOk");
        if (cancelBtn) cancelBtn.addEventListener("click", function () { resolveConfirm(false); });
        if (closeBtn) closeBtn.addEventListener("click", function () { resolveConfirm(false); });
        if (okBtn) okBtn.addEventListener("click", function () { resolveConfirm(true); });

        // Admin sidebar toggle
        var toggleBtn = document.getElementById("sidebarToggleBtn");
        var shell = document.getElementById("adminShell");
        if (toggleBtn && shell) {
            toggleBtn.addEventListener("click", function () {
                if (window.innerWidth <= 768) {
                    shell.classList.toggle("sidebar-open");
                } else {
                    shell.classList.toggle("sidebar-collapsed");
                }
            });
        }
    });

    window.MC_UI = {
        escapeHtml: escapeHtml,
        formatPrice: formatPrice,
        formatDate: formatDate,
        toast: toast,
        openModal: openModal,
        closeModal: closeModal,
        confirm: confirm,
        stockBadgeHtml: stockBadgeHtml,
        getQueryParam: getQueryParam
    };
})(window);
