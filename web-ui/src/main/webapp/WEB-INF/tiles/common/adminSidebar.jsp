<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<aside class="admin-sidebar" id="adminSidebar">
    <div class="sidebar-brand">
        <a href="${pageContext.request.contextPath}/admin" class="brand-logo brand-logo-light">
            <span class="brand-icon">MC</span>
            <span class="brand-text">Med<strong>Cart</strong></span>
        </a>
        <span class="sidebar-tag">ADMIN</span>
    </div>

    <nav class="sidebar-nav">
        <div class="sidebar-section-label">Overview</div>
        <a href="${pageContext.request.contextPath}/admin" class="sidebar-link ${activeNav == 'dashboard' ? 'active' : ''}">
            <span class="sidebar-ico">&#9632;</span> Dashboard
        </a>

        <div class="sidebar-section-label">Operations</div>
        <a href="${pageContext.request.contextPath}/admin/products" class="sidebar-link ${activeNav == 'admin-products' ? 'active' : ''}">
            <span class="sidebar-ico">&#128138;</span> Medicines
        </a>
        <a href="${pageContext.request.contextPath}/admin/inventory" class="sidebar-link ${activeNav == 'admin-inventory' ? 'active' : ''}">
            <span class="sidebar-ico">&#127978;</span> Inventory
        </a>
        <a href="${pageContext.request.contextPath}/admin/orders" class="sidebar-link ${activeNav == 'admin-orders' ? 'active' : ''}">
            <span class="sidebar-ico">&#129534;</span> Orders
        </a>

        <div class="sidebar-section-label">Security &amp; System</div>
        <a href="${pageContext.request.contextPath}/admin/users" class="sidebar-link ${activeNav == 'admin-users' ? 'active' : ''}">
            <span class="sidebar-ico">&#128101;</span> Users &amp; Audit
        </a>
        <a href="${pageContext.request.contextPath}/admin/system" class="sidebar-link ${activeNav == 'admin-system' ? 'active' : ''}">
            <span class="sidebar-ico">&#9881;</span> Services &amp; Ports
        </a>
    </nav>

    <div class="sidebar-footer">
        <a href="${pageContext.request.contextPath}/" class="sidebar-link">&larr; Back to Store</a>
    </div>
</aside>
