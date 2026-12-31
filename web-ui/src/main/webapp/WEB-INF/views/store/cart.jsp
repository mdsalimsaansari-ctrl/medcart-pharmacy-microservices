<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<section class="section">
    <div class="container">
        <div class="page-head">
            <div>
                <h1>Shopping Cart &amp; Checkout</h1>
                <p class="muted">Placing an order requires sign-in (JWT), checks stock via OpenFeign, deducts inventory, and publishes an event to Kafka.</p>
            </div>
            <button type="button" class="btn btn-ghost btn-sm hidden" id="clearCartBtn">Clear Cart</button>
        </div>

        <div id="orderSuccessCard" class="card success-banner hidden"></div>

        <div class="cart-layout" id="cartContent">
            <div class="card cart-items-panel" id="cartItemsContainer">
                <div class="loading-state">Loading cart...</div>
            </div>

            <aside class="card cart-summary-panel" id="cartSummaryPanel">
                <h2>Order Summary</h2>
                <div class="form-group">
                    <label for="checkoutEmailInput">Customer Email</label>
                    <input type="email" id="checkoutEmailInput" class="form-control" placeholder="customer@medcart.com"/>
                </div>
                <div class="summary-rows">
                    <div class="summary-row"><span>Items</span><strong id="summaryItemCount">0</strong></div>
                    <div class="summary-row"><span>Delivery</span><strong class="text-success">Free</strong></div>
                    <div class="summary-divider"></div>
                    <div class="summary-row summary-total"><span>Total</span><strong id="summaryTotalAmount">$0.00</strong></div>
                </div>
                <button type="button" class="btn btn-primary btn-block btn-lg" id="placeOrderBtn">Place Order</button>
                <p class="form-hint" id="checkoutAuthHint"></p>
            </aside>
        </div>
    </div>
</section>
