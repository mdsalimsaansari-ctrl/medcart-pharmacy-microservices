<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="section" data-sku-code="<c:out value='${skuCode}'/>" id="productDetailRoot">
    <div class="container">
        <nav class="breadcrumb">
            <a href="${pageContext.request.contextPath}/">Home</a>
            <span>/</span>
            <a href="${pageContext.request.contextPath}/products">Catalog</a>
            <span>/</span>
            <span id="detailCrumbSku"><c:out value="${skuCode}"/></span>
        </nav>

        <div class="product-detail-card card" id="productDetailContainer">
            <div class="loading-state">Loading product details...</div>
        </div>
    </div>
</section>
