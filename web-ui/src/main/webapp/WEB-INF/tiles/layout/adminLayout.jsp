<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <jsp:include page="/WEB-INF/tiles/common/meta.jsp"/>
</head>
<body class="admin-body">
    <div class="admin-shell" id="adminShell">
        <jsp:include page="/WEB-INF/tiles/common/adminSidebar.jsp"/>

        <div class="admin-main-wrap">
            <header class="admin-topbar">
                <div class="admin-topbar-left">
                    <button type="button" class="btn-icon" id="sidebarToggleBtn" aria-label="Toggle sidebar">
                        &#9776;
                    </button>
                    <span class="admin-breadcrumb">MedCart Pharmacy Admin</span>
                </div>
                <div class="admin-topbar-right">
                    <a href="${pageContext.request.contextPath}/" class="btn btn-ghost btn-sm">View Storefront</a>
                    <div class="admin-user-pill" id="adminUserPill">
                        <span class="avatar-dot" id="adminAvatar">A</span>
                        <span id="adminUserEmail">Checking session...</span>
                        <span class="badge badge-info" id="adminUserRole">ROLE</span>
                    </div>
                    <button type="button" class="btn btn-outline btn-sm" id="adminLogoutBtn">Logout</button>
                </div>
            </header>

            <main class="admin-content">
                <div id="adminAccessBanner" class="alert alert-warning hidden"></div>
                <jsp:include page="${bodyJsp}"/>
            </main>
        </div>
    </div>

    <jsp:include page="/WEB-INF/tiles/common/toast.jsp"/>
    <jsp:include page="/WEB-INF/tiles/common/scripts.jsp"/>
</body>
</html>
