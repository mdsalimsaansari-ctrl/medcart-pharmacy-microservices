<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!-- Toast Notification Stack -->
<div class="toast-container" id="toastContainer" aria-live="polite"></div>

<!-- Reusable Confirmation Modal -->
<div class="modal-backdrop hidden" id="confirmModal">
    <div class="modal-dialog modal-sm">
        <div class="modal-header">
            <h3 id="confirmModalTitle">Confirm Action</h3>
            <button type="button" class="modal-close" id="confirmModalClose">&times;</button>
        </div>
        <div class="modal-body">
            <p id="confirmModalMessage">Are you sure you want to proceed?</p>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-ghost" id="confirmModalCancel">Cancel</button>
            <button type="button" class="btn btn-danger" id="confirmModalOk">Confirm</button>
        </div>
    </div>
</div>
