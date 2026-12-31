<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Services, Ports &amp; Communication Map</h1>
        <p class="muted">Complete directory of MedCart microservices, databases, message broker, and quick tool links.</p>
    </div>
    <button type="button" class="btn btn-outline btn-sm" id="systemPingBtn">Check Gateway Health</button>
</div>

<div class="card table-card">
    <div class="card-header">
        <h3>Spring Boot Microservices &amp; Infrastructure</h3>
        <span class="badge badge-info" id="gatewayHealthBadge">Gateway: Checking...</span>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Component</th>
                    <th>Port</th>
                    <th>Database / Storage</th>
                    <th>Communication Role</th>
                    <th class="text-right">Quick Link</th>
                </tr>
            </thead>
            <tbody id="systemServicesBody"></tbody>
        </table>
    </div>
</div>

<div class="card system-flow-card">
    <h3>How Services Talk</h3>
    <div class="comm-grid">
        <div class="comm-box comm-rest">
            <span class="badge badge-info">REST API</span>
            <h4>Client &rarr; API Gateway &rarr; Service</h4>
            <p>All browser requests hit <code>http://localhost:8080/api/**</code>. Public catalog reads pass through; mutations and orders verify JWT locally at the Gateway.</p>
        </div>
        <div class="comm-box comm-feign">
            <span class="badge badge-warning">OpenFeign (Sync)</span>
            <h4>Order Service &rarr; Inventory Service</h4>
            <p>During <code>POST /api/orders</code>, <code>order-service</code> calls <code>inventory-service</code> via Eureka to check batch stock and deduct quantities before confirming.</p>
        </div>
        <div class="comm-box comm-kafka">
            <span class="badge badge-danger">Kafka (Async)</span>
            <h4>Order Service &rarr; <code>pharmacy-order-placed-topic</code></h4>
            <p>After saving the order, <code>OrderPlacedEvent</code> JSON is published asynchronously to Kafka (<code>:9092</code>, 3 partitions) for downstream payment/notification consumers.</p>
        </div>
    </div>
</div>
