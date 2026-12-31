<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="section" data-order-number="<c:out value='${orderNumber}'/>" id="orderDetailRoot">
    <div class="container">
        <nav class="breadcrumb">
            <a href="${pageContext.request.contextPath}/">Home</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/orders">Orders</a>
            <span>/</span>
            <span><c:out value="${orderNumber}"/></span>
        </nav>

        <div id="orderDetailContainer" class="card order-receipt-card">
            <div class="loading-state">Loading order receipt...</div>
        </div>
    </div>
</section>
