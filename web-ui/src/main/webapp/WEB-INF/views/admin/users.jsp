<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Users &amp; Security Audit</h1>
        <p class="muted">Requires <strong>ROLE_ADMIN</strong> JWT &middot; <code>auth-service (:8085)</code> &middot; DB: <code>medcart_auth</code></p>
    </div>
    <button type="button" class="btn btn-outline btn-sm" id="adminUsersRefreshBtn">Refresh</button>
</div>

<div class="card table-card">
    <div class="card-header">
        <input type="text" id="adminUserSearch" class="form-control form-control-sm" placeholder="Filter by email, name, or role..." style="max-width: 320px;"/>
        <span class="muted" id="adminUserCount">0 users</span>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Failed Attempts</th>
                    <th>Lock Status</th>
                    <th>Created</th>
                    <th class="text-right">Actions</th>
                </tr>
            </thead>
            <tbody id="adminUsersBody">
                <tr><td colspan="8" class="text-center muted">Loading users...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<!-- Login Audit History Modal -->
<div class="modal-backdrop hidden" id="auditModal">
    <div class="modal-dialog modal-lg">
        <div class="modal-header">
            <h3 id="auditModalTitle">Login Audit History</h3>
            <button type="button" class="modal-close" id="auditModalClose">&times;</button>
        </div>
        <div class="modal-body">
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Timestamp</th>
                            <th>IP Address</th>
                            <th>Outcome</th>
                            <th>Failure Reason</th>
                        </tr>
                    </thead>
                    <tbody id="auditModalBody">
                        <tr><td colspan="4" class="text-center muted">Loading audit logs...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-ghost" id="auditModalDoneBtn">Close</button>
        </div>
    </div>
</div>
