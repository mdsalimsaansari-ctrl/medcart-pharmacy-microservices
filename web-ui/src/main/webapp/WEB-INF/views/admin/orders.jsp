<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Manage Orders</h1>
        <p class="muted">All orders from <code>order-service (:8082)</code> &middot; DB: <code>medcart_order.orders</code></p>
    </div>
    <button type="button" class="btn btn-outline btn-sm" id="adminOrdersRefreshBtn">Refresh</button>
</div>

<div class="card table-card">
    <div class="card-header">
        <input type="text" id="adminOrderSearch" class="form-control form-control-sm" placeholder="Filter by order number or customer email..." style="max-width: 340px;"/>
        <span class="muted" id="adminOrderCount">0 orders</span>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Order Number</th>
                    <th>Customer Email</th>
                    <th>Items</th>
                    <th>Total Amount</th>
                    <th>Status</th>
                    <th>Created At</th>
                    <th class="text-right">Action</th>
                </tr>
            </thead>
            <tbody id="adminOrdersBody">
                <tr><td colspan="7" class="text-center muted">Loading orders...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<!-- Order Inspection Modal -->
<div class="modal-backdrop hidden" id="orderInspectModal">
    <div class="modal-dialog modal-lg">
        <div class="modal-header">
            <h3 id="orderInspectTitle">Order Details</h3>
            <button type="button" class="modal-close" id="orderInspectClose">&times;</button>
        </div>
        <div class="modal-body" id="orderInspectBody"></div>
        <div class="modal-footer">
            <button type="button" class="btn btn-ghost" id="orderInspectDoneBtn">Close</button>
        </div>
    </div>
</div>
