package com.medcart.ui.config;

import com.medcart.ui.util.UiRoutes;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Central Tiles-style layout definition registry mapping logical view names
 * to master layouts, body JSPs, active navigation keys, and page-specific assets.
 * Mirrors /WEB-INF/tiles/tiles-defs.xml.
 */
@Component
public class TilesLayoutRegistry {

    private static final String BASE_LAYOUT = "tiles/layout/baseLayout";
    private static final String AUTH_LAYOUT = "tiles/layout/authLayout";
    private static final String ADMIN_LAYOUT = "tiles/layout/adminLayout";

    private final Map<String, TilesLayoutDefinition> definitions = Map.ofEntries(
            // Storefront pages
            Map.entry(UiRoutes.TILE_HOME, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_HOME)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("MedCart Pharmacy — Medicines & Healthcare Delivered")
                    .bodyJsp("/WEB-INF/views/store/home.jsp")
                    .activeNav("home")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/home.js")
                    .build()),
            Map.entry(UiRoutes.TILE_PRODUCTS, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_PRODUCTS)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("Medicine Catalog — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/store/products.jsp")
                    .activeNav("products")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/products.js")
                    .build()),
            Map.entry(UiRoutes.TILE_PRODUCT_DETAIL, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_PRODUCT_DETAIL)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("Medicine Details — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/store/product-detail.jsp")
                    .activeNav("products")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/product-detail.js")
                    .build()),
            Map.entry(UiRoutes.TILE_CART, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_CART)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("Pharmacy Cart & Checkout — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/store/cart.jsp")
                    .activeNav("cart")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/cart.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ORDERS, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ORDERS)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("My Orders — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/store/orders.jsp")
                    .activeNav("orders")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/orders.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ORDER_DETAIL, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ORDER_DETAIL)
                    .layoutView(BASE_LAYOUT)
                    .pageTitle("Order Receipt — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/store/order-detail.jsp")
                    .activeNav("orders")
                    .pageCss("/resources/css/store.css")
                    .pageJs("/resources/js/pages/order-detail.js")
                    .build()),

            // Authentication pages
            Map.entry(UiRoutes.TILE_LOGIN, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_LOGIN)
                    .layoutView(AUTH_LAYOUT)
                    .pageTitle("Sign In — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/auth/login.jsp")
                    .activeNav("login")
                    .pageCss("/resources/css/auth.css")
                    .pageJs("/resources/js/pages/login.js")
                    .build()),
            Map.entry(UiRoutes.TILE_REGISTER, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_REGISTER)
                    .layoutView(AUTH_LAYOUT)
                    .pageTitle("Create Account — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/auth/register.jsp")
                    .activeNav("register")
                    .pageCss("/resources/css/auth.css")
                    .pageJs("/resources/js/pages/register.js")
                    .build()),

            // Admin console pages
            Map.entry(UiRoutes.TILE_ADMIN_DASHBOARD, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_DASHBOARD)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Admin Dashboard — MedCart Pharmacy")
                    .bodyJsp("/WEB-INF/views/admin/dashboard.jsp")
                    .activeNav("dashboard")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-dashboard.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ADMIN_PRODUCTS, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_PRODUCTS)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Manage Medicines — MedCart Pharmacy Admin")
                    .bodyJsp("/WEB-INF/views/admin/products.jsp")
                    .activeNav("admin-products")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-products.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ADMIN_INVENTORY, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_INVENTORY)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Manage Stock — MedCart Pharmacy Admin")
                    .bodyJsp("/WEB-INF/views/admin/inventory.jsp")
                    .activeNav("admin-inventory")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-inventory.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ADMIN_ORDERS, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_ORDERS)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Manage Orders — MedCart Pharmacy Admin")
                    .bodyJsp("/WEB-INF/views/admin/orders.jsp")
                    .activeNav("admin-orders")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-orders.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ADMIN_USERS, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_USERS)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Users & Security Audit — MedCart Pharmacy Admin")
                    .bodyJsp("/WEB-INF/views/admin/users.jsp")
                    .activeNav("admin-users")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-users.js")
                    .build()),
            Map.entry(UiRoutes.TILE_ADMIN_SYSTEM, TilesLayoutDefinition.builder()
                    .name(UiRoutes.TILE_ADMIN_SYSTEM)
                    .layoutView(ADMIN_LAYOUT)
                    .pageTitle("Services & Architecture — MedCart Pharmacy Admin")
                    .bodyJsp("/WEB-INF/views/admin/system.jsp")
                    .activeNav("admin-system")
                    .pageCss("/resources/css/admin.css")
                    .pageJs("/resources/js/pages/admin-system.js")
                    .build())
    );

    public TilesLayoutDefinition getDefinition(String name) {
        TilesLayoutDefinition def = definitions.get(name);
        if (def == null) {
            throw new IllegalArgumentException("Unknown Tiles layout definition: " + name);
        }
        return def;
    }
}
