<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <jsp:include page="/WEB-INF/tiles/common/meta.jsp"/>
</head>
<body class="auth-body">
    <div class="auth-wrapper">
        <aside class="auth-brand-panel">
            <a href="${pageContext.request.contextPath}/" class="brand-logo brand-logo-light">
                <span class="brand-icon">MC</span>
                <span class="brand-text">Med<strong>Cart</strong></span>
            </a>
            <div class="auth-brand-copy">
                <h1>Genuine medicines &amp; healthcare, powered by microservices.</h1>
                <p>Real-time pharmacy catalog with JWT authentication, Eureka service discovery, synchronous OpenFeign stock checks, and asynchronous Kafka order events.</p>
            </div>
            <div class="auth-service-pills">
                <span>Gateway :8080</span>
                <span>Auth :8085</span>
                <span>Products :8081</span>
                <span>Orders :8082</span>
                <span>Inventory :8083</span>
                <span>Kafka :9092</span>
            </div>
        </aside>

        <section class="auth-form-panel">
            <div class="auth-form-card">
                <jsp:include page="${bodyJsp}"/>
            </div>
        </section>
    </div>

    <jsp:include page="/WEB-INF/tiles/common/toast.jsp"/>
    <jsp:include page="/WEB-INF/tiles/common/scripts.jsp"/>
</body>
</html>
