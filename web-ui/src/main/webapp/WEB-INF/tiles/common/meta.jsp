<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<meta charset="UTF-8"/>
<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
<title><c:out value="${pageTitle}" default="MedCart"/></title>

<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/variables.css"/>
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/base.css"/>
<c:if test="${not empty pageCss}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}${pageCss}"/>
</c:if>

<script>
    window.MEDCART_ENV = {
        contextPath: "${pageContext.request.contextPath}",
        gatewayBaseUrl: "${gatewayBaseUrl}",
        eurekaDashboardUrl: "${eurekaDashboardUrl}",
        adminerUrl: "${adminerUrl}",
        activeNav: "${activeNav}"
    };
</script>
