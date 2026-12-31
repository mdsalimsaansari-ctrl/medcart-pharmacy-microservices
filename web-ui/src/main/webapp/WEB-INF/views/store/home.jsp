<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<section class="hero-section">
    <div class="container hero-grid">
        <div class="hero-copy">
            <span class="hero-eyebrow">Licensed Digital Pharmacy Platform</span>
            <h1>Genuine medicines &amp; health essentials, delivered fast.</h1>
            <p>Browse live stock across pain relief, prescription antibiotics, cold &amp; allergy, vitamins, cardiac care, and medical devices. Every order verifies stock in real time via OpenFeign and publishes events to Apache Kafka.</p>
            <div class="hero-actions">
                <a href="${pageContext.request.contextPath}/products" class="btn btn-primary btn-lg">Browse Medicines</a>
                <a href="${pageContext.request.contextPath}/admin/system" class="btn btn-outline btn-lg">View System Ports</a>
            </div>
            <div class="hero-stats">
                <div><strong>6</strong><span>Microservices</span></div>
                <div><strong>4</strong><span>Postgres DBs</span></div>
                <div><strong>Live</strong><span>Stock &amp; Events</span></div>
            </div>
        </div>
        <div class="hero-visual">
            <div class="hero-card">
                <div class="hero-card-badge">Live Architecture</div>
                <h3>Order Flow at Checkout</h3>
                <ol class="mini-flow-list">
                    <li><span>1</span> JWT verified locally at API Gateway (:8080)</li>
                    <li><span>2</span> Eureka (:8761) locates Order &amp; Inventory</li>
                    <li><span>3</span> OpenFeign checks &amp; deducts live stock</li>
                    <li><span>4</span> Order saved &amp; event sent to Kafka (:9092)</li>
                </ol>
            </div>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>Shop by Health Category</h2>
                <p class="muted">Explore medicines, wellness, and medical devices</p>
            </div>
            <a href="${pageContext.request.contextPath}/products" class="btn btn-ghost btn-sm">View All &rarr;</a>
        </div>
        <div class="category-grid" id="homeCategoryGrid"></div>
    </div>
</section>

<section class="section section-alt">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>Featured Medicines &amp; Healthcare</h2>
                <p class="muted">Live prices &amp; stock fetched from Product and Inventory services</p>
            </div>
            <a href="${pageContext.request.contextPath}/products" class="btn btn-outline btn-sm">Browse Full Catalog</a>
        </div>
        <div class="product-grid" id="homeFeaturedGrid">
            <div class="loading-state">Loading pharmacy catalog...</div>
        </div>
    </div>
</section>
