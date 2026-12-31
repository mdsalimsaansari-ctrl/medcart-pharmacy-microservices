<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<footer class="site-footer">
    <div class="container footer-grid">
        <div>
            <div class="brand-logo brand-logo-light">
                <span class="brand-icon">MC</span>
                <span class="brand-text">Med<strong>Cart</strong></span>
            </div>
            <p class="footer-desc">
                Microservices online pharmacy powered by Spring Boot 3, Spring Cloud Gateway, Eureka, OpenFeign, Apache Kafka, and PostgreSQL.
            </p>
        </div>

        <div>
            <h4>Shop</h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/products">All Medicines</a></li>
                <li><a href="${pageContext.request.contextPath}/products?category=PAIN_AND_FEVER">Pain &amp; Fever</a></li>
                <li><a href="${pageContext.request.contextPath}/products?category=COLD_AND_ALLERGY">Cold &amp; Allergy</a></li>
                <li><a href="${pageContext.request.contextPath}/products?category=VITAMINS_AND_SUPPLEMENTS">Vitamins &amp; Immunity</a></li>
            </ul>
        </div>

        <div>
            <h4>Account</h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/auth/login">Sign In</a></li>
                <li><a href="${pageContext.request.contextPath}/auth/register">Create Account</a></li>
                <li><a href="${pageContext.request.contextPath}/orders">My Orders</a></li>
                <li><a href="${pageContext.request.contextPath}/cart">Cart &amp; Checkout</a></li>
            </ul>
        </div>

        <div>
            <h4>Platform Tools</h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/admin">Admin Console</a></li>
                <li><a href="${eurekaDashboardUrl}" target="_blank" rel="noopener">Eureka Registry (:8761)</a></li>
                <li><a href="${gatewayBaseUrl}/swagger-ui.html" target="_blank" rel="noopener">Gateway Swagger (:8080)</a></li>
                <li><a href="${adminerUrl}" target="_blank" rel="noopener">Adminer DB UI (:8088)</a></li>
            </ul>
        </div>
    </div>
    <div class="footer-bottom">
        <div class="container footer-bottom-inner">
            <span>&copy; 2026 MedCart Pharmacy Microservices</span>
            <span class="footer-ports">UI :8086 &middot; Gateway :8080 &middot; Auth :8085 &middot; Product :8081 &middot; Order :8082 &middot; Inventory :8083</span>
        </div>
    </div>
</footer>
