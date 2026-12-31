<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <jsp:include page="/WEB-INF/tiles/common/meta.jsp"/>
</head>
<body class="store-body">
    <jsp:include page="/WEB-INF/tiles/common/navbar.jsp"/>

    <main class="store-main">
        <jsp:include page="${bodyJsp}"/>
    </main>

    <jsp:include page="/WEB-INF/tiles/common/footer.jsp"/>
    <jsp:include page="/WEB-INF/tiles/common/toast.jsp"/>
    <jsp:include page="/WEB-INF/tiles/common/scripts.jsp"/>
</body>
</html>
