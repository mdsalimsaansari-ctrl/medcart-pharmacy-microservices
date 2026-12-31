package com.medcart.ui.util;

/**
 * Centralized UI route paths and logical Tiles view definition names.
 * Single source of truth for all Spring MVC controllers.
 */
public final class UiRoutes {

    private UiRoutes() {
    }

    // Storefront routes
    public static final String HOME = "/";
    public static final String PRODUCTS = "/products";
    public static final String PRODUCT_DETAIL = "/products/{skuCode}";
    public static final String CART = "/cart";
    public static final String ORDERS = "/orders";
    public static final String ORDER_DETAIL = "/orders/{orderNumber}";

    // Auth routes
    public static final String AUTH_BASE = "/auth";
    public static final String LOGIN = "/login";
    public static final String REGISTER = "/register";

    // Admin routes
    public static final String ADMIN_BASE = "/admin";
    public static final String ADMIN_PRODUCTS = "/products";
    public static final String ADMIN_INVENTORY = "/inventory";
    public static final String ADMIN_ORDERS = "/orders";
    public static final String ADMIN_USERS = "/users";
    public static final String ADMIN_SYSTEM = "/system";

    // Logical Tiles definitions
    public static final String TILE_HOME = "store.home";
    public static final String TILE_PRODUCTS = "store.products";
    public static final String TILE_PRODUCT_DETAIL = "store.productDetail";
    public static final String TILE_CART = "store.cart";
    public static final String TILE_ORDERS = "store.orders";
    public static final String TILE_ORDER_DETAIL = "store.orderDetail";

    public static final String TILE_LOGIN = "auth.login";
    public static final String TILE_REGISTER = "auth.register";

    public static final String TILE_ADMIN_DASHBOARD = "admin.dashboard";
    public static final String TILE_ADMIN_PRODUCTS = "admin.products";
    public static final String TILE_ADMIN_INVENTORY = "admin.inventory";
    public static final String TILE_ADMIN_ORDERS = "admin.orders";
    public static final String TILE_ADMIN_USERS = "admin.users";
    public static final String TILE_ADMIN_SYSTEM = "admin.system";
}
