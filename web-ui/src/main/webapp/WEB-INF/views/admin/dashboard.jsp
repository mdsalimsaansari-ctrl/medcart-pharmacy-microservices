<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Dashboard Overview</h1>
        <p class="muted">Real-time metrics aggregated from Product, Inventory, Order, and Auth microservices.</p>
    </div>
    <button type="button" class="btn btn-outline btn-sm" id="dashRefreshBtn">Refresh Data</button>
</div>

<div class="kpi-grid">
    <div class="kpi-card">
        <span class="kpi-label">Total Medicines</span>
        <strong class="kpi-value" id="kpiProducts">--</strong>
        <a href="${pageContext.request.contextPath}/admin/products" class="kpi-link">Manage catalog &rarr;</a>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Total Stock Units</span>
        <strong class="kpi-value" id="kpiStockUnits">--</strong>
        <span class="kpi-sub" id="kpiLowStockSub">Checking low stock...</span>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Total Orders</span>
        <strong class="kpi-value" id="kpiOrders">--</strong>
        <a href="${pageContext.request.contextPath}/admin/orders" class="kpi-link">Inspect orders &rarr;</a>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Gross Revenue</span>
        <strong class="kpi-value" id="kpiRevenue">--</strong>
        <span class="kpi-sub">Confirmed orders</span>
    </div>
    <div class="kpi-card">
        <span class="kpi-label">Registered Users</span>
        <strong class="kpi-value" id="kpiUsers">--</strong>
        <a href="${pageContext.request.contextPath}/admin/users" class="kpi-link">Users &amp; audit &rarr;</a>
    </div>
</div>

<div class="admin-two-col">
    <div class="card table-card">
        <div class="card-header">
            <h3>Recent Orders</h3>
            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-ghost btn-sm">View All</a>
        </div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Order #</th>
                        <th>Customer</th>
                        <th>Total</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody id="dashRecentOrdersBody">
                    <tr><td colspan="4" class="text-center muted">Loading...</td></tr>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card table-card">
        <div class="card-header">
            <h3>Low Stock Alerts (&le; 20 units)</h3>
            <a href="${pageContext.request.contextPath}/admin/inventory" class="btn btn-ghost btn-sm">Restock</a>
        </div>
        <div class="table-responsive">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>SKU Code</th>
                        <th>Available</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody id="dashLowStockBody">
                    <tr><td colspan="3" class="text-center muted">Loading...</td></tr>
                </tbody>
            </table>
        </div>
    </div>
</div>
