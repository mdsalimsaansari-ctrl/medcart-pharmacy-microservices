<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!-- Core Plain JS Modules (Loaded in Strict Dependency Order) -->
<script src="${pageContext.request.contextPath}/resources/js/core/urls.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/core/config.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/core/ui.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/core/api.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/core/auth.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/core/cart.js"></script>

<!-- Page-Specific JS Module -->
<c:if test="${not empty pageJs}">
    <script src="${pageContext.request.contextPath}${pageJs}"></script>
</c:if>
