<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="auth-header">
    <h2>Sign in to MedCart Pharmacy</h2>
    <p class="muted">Authenticate via <code>auth-service (:8085)</code> to receive your JWT token.</p>
</div>

<div id="loginErrorAlert" class="alert alert-danger hidden"></div>

<form id="loginForm" class="auth-form" novalidate>
    <div class="form-group">
        <label for="loginEmail">Email Address</label>
        <input type="email" id="loginEmail" class="form-control" placeholder="you@medcart.com" required autocomplete="email"/>
    </div>
    <div class="form-group">
        <label for="loginPassword">Password</label>
        <input type="password" id="loginPassword" class="form-control" placeholder="Enter your password" required autocomplete="current-password"/>
    </div>
    <button type="submit" class="btn btn-primary btn-block btn-lg" id="loginSubmitBtn">Sign In</button>
</form>

<div class="demo-accounts">
    <div class="demo-label">Quick-fill seeded accounts (from <code>DataLoader.java</code>):</div>
    <div class="demo-chips">
        <button type="button" class="chip-btn" data-demo-email="customer@medcart.com" data-demo-pass="password123">
            Customer Demo
        </button>
        <button type="button" class="chip-btn chip-admin" data-demo-email="admin@medcart.com" data-demo-pass="admin123">
            Admin Demo
        </button>
    </div>
</div>

<p class="auth-switch">
    New to MedCart Pharmacy? <a href="${pageContext.request.contextPath}/auth/register">Create an account</a>
</p>
<p class="auth-switch">
    <a href="${pageContext.request.contextPath}/" class="muted">&larr; Continue browsing as guest</a>
</p>
