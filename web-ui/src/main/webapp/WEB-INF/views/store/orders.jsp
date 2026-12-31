<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<section class="section">
    <div class="container">
        <div class="page-head">
            <div>
                <h1>My Orders</h1>
                <p class="muted">Secured endpoint &mdash; fetches orders from <code>order-service (:8082)</code> via API Gateway JWT validation.</p>
            </div>
            <form class="inline-lookup" id="orderLookupForm">
                <input type="text" id="orderLookupInput" class="form-control" placeholder="Lookup ORD-XXXXXXXX..."/>
                <button type="submit" class="btn btn-outline btn-sm">Find Order</button>
            </form>
        </div>

        <div id="ordersAuthPrompt" class="card empty-state hidden">
            <h3>Sign in to view your orders</h3>
            <p class="muted">The <code>/api/orders</code> endpoint is protected by JWT authentication at the API Gateway.</p>
            <a href="${pageContext.request.contextPath}/auth/login?next=/orders" class="btn btn-primary">Sign In</a>
        </div>

        <div class="card table-card" id="ordersTableCard">
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Order Number</th>
                            <th>Customer</th>
                            <th>Items</th>
                            <th>Total</th>
                            <th>Status</th>
                            <th>Created</th>
                            <th class="text-right">Action</th>
                        </tr>
                    </thead>
                    <tbody id="ordersTableBody">
                        <tr><td colspan="7" class="text-center muted">Loading orders...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</section>
