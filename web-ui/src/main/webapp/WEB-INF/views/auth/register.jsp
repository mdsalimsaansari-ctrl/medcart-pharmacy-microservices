<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="auth-header">
    <h2>Create your account</h2>
    <p class="muted">Public sign-up registers a <strong>CUSTOMER</strong> account in <code>medcart_auth</code>.</p>
</div>

<div id="registerErrorAlert" class="alert alert-danger hidden"></div>

<form id="registerForm" class="auth-form" novalidate>
    <div class="form-group">
        <label for="regName">Full Name</label>
        <input type="text" id="regName" class="form-control" placeholder="Jane Doe" minlength="2" maxlength="100" required/>
    </div>
    <div class="form-group">
        <label for="regEmail">Email Address</label>
        <input type="email" id="regEmail" class="form-control" placeholder="jane.doe@medcart.com" required/>
    </div>
    <div class="form-group">
        <label for="regPassword">Password</label>
        <input type="password" id="regPassword" class="form-control" placeholder="Minimum 6 characters" minlength="6" maxlength="50" required/>
    </div>
    <div class="form-group">
        <label for="regConfirmPassword">Confirm Password</label>
        <input type="password" id="regConfirmPassword" class="form-control" placeholder="Re-enter password" required/>
    </div>
    <button type="submit" class="btn btn-primary btn-block btn-lg" id="registerSubmitBtn">Create Account</button>
</form>

<p class="auth-switch">
    Already have an account? <a href="${pageContext.request.contextPath}/auth/login">Sign in</a>
</p>
