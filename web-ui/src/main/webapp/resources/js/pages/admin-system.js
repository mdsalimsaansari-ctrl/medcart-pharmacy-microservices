(function () {
    "use strict";

    var ui = window.MC_UI;
    var api = window.MC_API;
    var urls = window.MC_URLS;

    var SERVICES = [
        { name: "web-ui (This App)", port: "8086", db: "None (localStorage cart + JWT)", role: "JSP + Tiles + Plain JS Storefront & Admin UI", link: urls.PAGES.HOME, linkLabel: "Open Store" },
        { name: "api-gateway", port: "8080", db: "None", role: "Spring Cloud Gateway, CORS, JWT filter, lb:// routing", link: urls.SWAGGER_GATEWAY, linkLabel: "Swagger" },
        { name: "discovery-service", port: "8761", db: "None", role: "Netflix Eureka Server (live service registry)", link: urls.EUREKA, linkLabel: "Eureka UI" },
        { name: "auth-service", port: "8085", db: "medcart_auth (Postgres :5432)", role: "Signup, login, JWT signing, lockout, audit logs", link: urls.SWAGGER_AUTH, linkLabel: "Swagger" },
        { name: "product-service", port: "8081", db: "medcart_product (Postgres :5432)", role: "Pharmacy catalog CRUD, search, category filter", link: urls.SWAGGER_PRODUCT, linkLabel: "Swagger" },
        { name: "order-service", port: "8082", db: "medcart_order (Postgres :5432)", role: "Order placement, OpenFeign client, Kafka producer", link: urls.SWAGGER_ORDER, linkLabel: "Swagger" },
        { name: "inventory-service", port: "8083", db: "medcart_inventory (Postgres :5432)", role: "SKU stock checks, updates & order deductions", link: urls.SWAGGER_INVENTORY, linkLabel: "Swagger" },
        { name: "medcart-postgres", port: "5432", db: "4 isolated PostgreSQL 15 databases", role: "Persistent database container (Docker)", link: urls.ADMINER, linkLabel: "Adminer" },
        { name: "medcart-kafka", port: "9092", db: "Topic: pharmacy-order-placed-topic (3 partitions)", role: "Async KRaft event broker (Docker)", link: null, linkLabel: "CLI" },
        { name: "medcart-adminer", port: "8088", db: "Web SQL client -> postgres:5432", role: "Browser DB viewer (System: PostgreSQL)", link: urls.ADMINER, linkLabel: "Open UI" }
    ];

    function renderServices() {
        var tbody = document.getElementById("systemServicesBody");
        tbody.innerHTML = SERVICES.map(function (s) {
            var action = s.link
                ? '<a class="btn btn-outline btn-sm" href="' + s.link + '" target="_blank" rel="noopener">' + ui.escapeHtml(s.linkLabel) + '</a>'
                : '<span class="badge badge-neutral">Terminal CLI</span>';
            return '<tr>' +
                '<td><strong>' + ui.escapeHtml(s.name) + '</strong></td>' +
                '<td><code>:' + ui.escapeHtml(s.port) + '</code></td>' +
                '<td>' + ui.escapeHtml(s.db) + '</td>' +
                '<td class="muted">' + ui.escapeHtml(s.role) + '</td>' +
                '<td class="text-right">' + action + '</td>' +
            '</tr>';
        }).join("");
    }

    async function checkGateway() {
        var badge = document.getElementById("gatewayHealthBadge");
        badge.className = "badge badge-info";
        badge.textContent = "Gateway: Checking...";
        try {
            var res = await api.get(urls.API.HEALTH, { skipAuth: true });
            badge.className = "badge badge-success";
            badge.textContent = "Gateway: " + ((res && res.status) || "UP");
        } catch (err) {
            badge.className = "badge badge-danger";
            badge.textContent = "Gateway: UNREACHABLE";
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        renderServices();
        checkGateway();
        document.getElementById("systemPingBtn").addEventListener("click", checkGateway);
    });
})();
