<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="site-header">
    <div class="container header-inner">
        <a href="${pageContext.request.contextPath}/" class="brand-logo">
            <span class="brand-icon">MC</span>
            <span class="brand-text">Med<strong>Cart</strong></span>
        </a>

        <form class="header-search" id="globalSearchForm" action="${pageContext.request.contextPath}/products" method="get">
            <input type="text" name="keyword" id="globalSearchInput" placeholder="Search paracetamol, vitamins, thermometer, syrup..." autocomplete="off"/>
            <button type="submit" class="btn btn-primary btn-sm">Search</button>
        </form>

        <nav class="header-nav">
            <a href="${pageContext.request.contextPath}/" class="nav-link ${activeNav == 'home' ? 'active' : ''}">Home</a>
            <a href="${pageContext.request.contextPath}/products" class="nav-link ${activeNav == 'products' ? 'active' : ''}">Catalog</a>
            <a href="${pageContext.request.contextPath}/orders" class="nav-link ${activeNav == 'orders' ? 'active' : ''}">Orders</a>
            <a href="${pageContext.request.contextPath}/admin" class="nav-link nav-link-admin hidden" id="navAdminLink">Admin</a>

            <a href="${pageContext.request.contextPath}/cart" class="cart-btn ${activeNav == 'cart' ? 'active' : ''}" title="Shopping Cart">
                <span>Cart</span>
                <span class="cart-badge" id="navCartCount">0</span>
            </a>

            <div class="nav-auth" id="navGuestActions">
                <a href="${pageContext.request.contextPath}/auth/login" class="btn btn-ghost btn-sm">Sign In</a>
                <a href="${pageContext.request.contextPath}/auth/register" class="btn btn-primary btn-sm">Sign Up</a>
            </div>

            <div class="nav-user hidden" id="navUserMenu">
                <span class="user-chip" id="navUserChip">
                    <span class="avatar-dot" id="navUserAvatar">U</span>
                    <span id="navUserEmail"></span>
                </span>
                <button type="button" class="btn btn-outline btn-sm" id="navLogoutBtn">Logout</button>
            </div>
        </nav>
    </div>
</header>
