/**
 * MedCart Centralized URL Registry (Single Source of Truth)
 * Every REST API endpoint and JSP page route lives here — never hardcode URLs in page scripts.
 */
(function (window) {
    "use strict";

    var env = window.MEDCART_ENV || {};
    var GATEWAY = (env.gatewayBaseUrl || "http://localhost:8080").replace(/\/$/, "");
    var CTX = (env.contextPath || "").replace(/\/$/, "");

    window.MC_URLS = {
        GATEWAY_BASE: GATEWAY,
        CONTEXT_PATH: CTX,

        // External Platform Dashboards
        EUREKA: env.eurekaDashboardUrl || "http://localhost:8761",
        ADMINER: env.adminerUrl || "http://localhost:8088",
        SWAGGER_GATEWAY: GATEWAY + "/swagger-ui.html",
        SWAGGER_PRODUCT: "http://localhost:8081/swagger-ui.html",
        SWAGGER_ORDER: "http://localhost:8082/swagger-ui.html",
        SWAGGER_INVENTORY: "http://localhost:8083/swagger-ui.html",
        SWAGGER_AUTH: "http://localhost:8085/swagger-ui.html",

        // UI Page Routes
        PAGES: {
            HOME: CTX + "/",
            PRODUCTS: CTX + "/products",
            PRODUCT_DETAIL: function (sku) { return CTX + "/products/" + encodeURIComponent(sku); },
            CART: CTX + "/cart",
            ORDERS: CTX + "/orders",
            ORDER_DETAIL: function (orderNo) { return CTX + "/orders/" + encodeURIComponent(orderNo); },
            LOGIN: CTX + "/auth/login",
            REGISTER: CTX + "/auth/register",
            ADMIN: CTX + "/admin",
            ADMIN_PRODUCTS: CTX + "/admin/products",
            ADMIN_INVENTORY: CTX + "/admin/inventory",
            ADMIN_ORDERS: CTX + "/admin/orders",
            ADMIN_USERS: CTX + "/admin/users",
            ADMIN_SYSTEM: CTX + "/admin/system"
        },

        // Backend Microservice APIs (All Routed Through API Gateway :8080)
        API: {
            HEALTH: GATEWAY + "/actuator/health",

            // auth-service (:8085)
            AUTH_SIGNUP: GATEWAY + "/api/auth/signup",
            AUTH_LOGIN: GATEWAY + "/api/auth/login",
            AUTH_VALIDATE: GATEWAY + "/api/auth/validate",
            AUTH_USERS: GATEWAY + "/api/auth/users",
            AUTH_USER_BY_EMAIL: function (email) { return GATEWAY + "/api/auth/users/" + encodeURIComponent(email); },
            AUTH_UNLOCK: function (email) { return GATEWAY + "/api/auth/admin/unlock/" + encodeURIComponent(email); },
            AUTH_AUDIT: function (email) { return GATEWAY + "/api/auth/admin/audit/" + encodeURIComponent(email); },

            // product-service (:8081)
            PRODUCTS: GATEWAY + "/api/products",
            PRODUCT_BY_ID: function (id) { return GATEWAY + "/api/products/" + encodeURIComponent(id); },
            PRODUCT_BY_SKU: function (sku) { return GATEWAY + "/api/products/sku/" + encodeURIComponent(sku); },
            PRODUCTS_BY_CATEGORY: function (cat) { return GATEWAY + "/api/products/category/" + encodeURIComponent(cat); },
            PRODUCTS_SEARCH: function (kw) { return GATEWAY + "/api/products/search?keyword=" + encodeURIComponent(kw); },

            // inventory-service (:8083)
            INVENTORY_ALL: GATEWAY + "/api/inventory/all",
            INVENTORY_BY_SKU: function (sku) { return GATEWAY + "/api/inventory/" + encodeURIComponent(sku); },
            INVENTORY_BATCH: function (skus) {
                var qs = skus.map(function (s) { return "skuCode=" + encodeURIComponent(s); }).join("&");
                return GATEWAY + "/api/inventory?" + qs;
            },
            INVENTORY_UPDATE: function (sku) { return GATEWAY + "/api/inventory/" + encodeURIComponent(sku) + "/stock"; },
            INVENTORY_DEDUCT: function (sku) { return GATEWAY + "/api/inventory/" + encodeURIComponent(sku) + "/deduct"; },

            // order-service (:8082)
            ORDERS: GATEWAY + "/api/orders",
            ORDER_BY_NUMBER: function (no) { return GATEWAY + "/api/orders/" + encodeURIComponent(no); }
        }
    };
})(window);
