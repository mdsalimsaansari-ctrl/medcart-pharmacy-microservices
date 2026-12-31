<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Manage Inventory</h1>
        <p class="muted">Stock levels on <code>inventory-service (:8083)</code> &middot; DB: <code>medcart_inventory.inventory</code></p>
    </div>
    <button type="button" class="btn btn-primary" id="addStockSkuBtn">+ Set New SKU Stock</button>
</div>

<div class="card table-card">
    <div class="card-header">
        <input type="text" id="adminInvSearch" class="form-control form-control-sm" placeholder="Filter by SKU code..." style="max-width: 300px;"/>
        <span class="muted" id="adminInvCount">0 SKUs</span>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>SKU Code</th>
                    <th>Available Quantity</th>
                    <th>Status</th>
                    <th class="text-right">Actions</th>
                </tr>
            </thead>
            <tbody id="adminInventoryBody">
                <tr><td colspan="4" class="text-center muted">Loading inventory...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<!-- Update Stock Modal -->
<div class="modal-backdrop hidden" id="stockModal">
    <div class="modal-dialog modal-sm">
        <div class="modal-header">
            <h3 id="stockModalTitle">Update Stock</h3>
            <button type="button" class="modal-close" id="stockModalClose">&times;</button>
        </div>
        <form id="stockForm">
            <input type="hidden" id="stockMode" value="set"/>
            <div class="modal-body">
                <div class="form-group">
                    <label for="stockSkuInput">SKU Code *</label>
                    <input type="text" id="stockSkuInput" class="form-control" placeholder="MED-PARACETAMOL-500" required/>
                </div>
                <div class="form-group">
                    <label for="stockQtyInput" id="stockQtyLabel">New Quantity *</label>
                    <input type="number" id="stockQtyInput" class="form-control" min="0" required/>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="stockModalCancel">Cancel</button>
                <button type="submit" class="btn btn-primary" id="stockSaveBtn">Save</button>
            </div>
        </form>
    </div>
</div>
