<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="admin-page-head">
    <div>
        <h1>Manage Medicines</h1>
        <p class="muted">CRUD operations on <code>product-service (:8081)</code> &middot; DB: <code>medcart_product.products</code></p>
    </div>
    <button type="button" class="btn btn-primary" id="addProductBtn">+ Add Medicine</button>
</div>

<div class="card table-card">
    <div class="card-header">
        <input type="text" id="adminProdSearch" class="form-control form-control-sm" placeholder="Filter by name, SKU, or category..." style="max-width: 320px;"/>
        <span class="muted" id="adminProdCount">0 products</span>
    </div>
    <div class="table-responsive">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>SKU Code</th>
                    <th>Name</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Unit</th>
                    <th>Active</th>
                    <th class="text-right">Actions</th>
                </tr>
            </thead>
            <tbody id="adminProductsBody">
                <tr><td colspan="8" class="text-center muted">Loading products...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<!-- Create / Edit Product Modal -->
<div class="modal-backdrop hidden" id="productModal">
    <div class="modal-dialog modal-lg">
        <div class="modal-header">
            <h3 id="productModalTitle">Add Product</h3>
            <button type="button" class="modal-close" id="productModalClose">&times;</button>
        </div>
        <form id="productForm">
            <input type="hidden" id="prodId"/>
            <div class="modal-body form-grid">
                <div class="form-group">
                    <label for="prodSku">SKU Code *</label>
                    <input type="text" id="prodSku" class="form-control" placeholder="MED-PARACETAMOL-500" minlength="3" maxlength="50" required/>
                </div>
                <div class="form-group">
                    <label for="prodName">Medicine Name *</label>
                    <input type="text" id="prodName" class="form-control" placeholder="Paracetamol 500mg Tablets" minlength="2" maxlength="150" required/>
                </div>
                <div class="form-group">
                    <label for="prodCategory">Category *</label>
                    <select id="prodCategory" class="form-control" required></select>
                </div>
                <div class="form-group">
                    <label for="prodPrice">Price (USD) *</label>
                    <input type="number" id="prodPrice" class="form-control" step="0.01" min="0.01" placeholder="4.99" required/>
                </div>
                <div class="form-group">
                    <label for="prodUnit">Unit *</label>
                    <input type="text" id="prodUnit" class="form-control" placeholder="strip, bottle, pack, device, box" required/>
                </div>
                <div class="form-group">
                    <label for="prodImage">Image URL (optional)</label>
                    <input type="url" id="prodImage" class="form-control" placeholder="https://..."/>
                </div>
                <div class="form-group form-group-full">
                    <label for="prodDescription">Description</label>
                    <textarea id="prodDescription" class="form-control" rows="2" maxlength="1000" placeholder="Short description..."></textarea>
                </div>
                <div class="form-group form-group-full checkbox-inline">
                    <label><input type="checkbox" id="prodActive" checked/> Active (visible in storefront)</label>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-ghost" id="productModalCancel">Cancel</button>
                <button type="submit" class="btn btn-primary" id="productSaveBtn">Save Product</button>
            </div>
        </form>
    </div>
</div>
