<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<section class="section">
    <div class="container">
        <div class="page-head">
            <div>
                <h1>Medicine &amp; Healthcare Catalog</h1>
                <p class="muted">Public browse &mdash; no sign-in required. Stock badges sync live from <code>inventory-service</code>.</p>
            </div>
            <div class="catalog-meta" id="catalogResultCount">Loading...</div>
        </div>

        <div class="filter-bar card">
            <div class="filter-search">
                <input type="text" id="catalogSearchInput" class="form-control" placeholder="Search by name, description, or SKU..."/>
            </div>
            <div class="filter-controls">
                <select id="catalogSortSelect" class="form-control">
                    <option value="featured">Sort: Featured</option>
                    <option value="price_asc">Price: Low to High</option>
                    <option value="price_desc">Price: High to Low</option>
                    <option value="name_asc">Name: A to Z</option>
                </select>
                <button type="button" class="btn btn-ghost btn-sm" id="catalogResetBtn">Reset</button>
            </div>
        </div>

        <div class="category-pills" id="catalogCategoryPills"></div>

        <div class="product-grid" id="catalogProductGrid">
            <div class="loading-state">Loading catalog...</div>
        </div>
    </div>
</section>
