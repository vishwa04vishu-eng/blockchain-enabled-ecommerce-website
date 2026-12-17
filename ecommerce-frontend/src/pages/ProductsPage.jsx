import { useEffect, useState, useCallback } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import api from '../api/axios'
import { formatPrice } from '../utils/format'
import './ProductsPage.css'

export default function ProductsPage() {
  const [products, setProducts]       = useState([])
  const [categories, setCategories]   = useState([])
  const [loading, setLoading]         = useState(true)
  const [totalPages, setTotalPages]   = useState(0)
  const [totalItems, setTotalItems]   = useState(0)

  const [searchParams, setSearchParams] = useSearchParams()

  // Read filters from URL so links & back-button work
  const keyword    = searchParams.get('keyword')    || ''
  const categoryId = searchParams.get('categoryId') || ''
  const sortBy     = searchParams.get('sortBy')     || 'id'
  const direction  = searchParams.get('direction')  || 'asc'
  const page       = parseInt(searchParams.get('page') || '0', 10)

  const fetchProducts = useCallback(() => {
    setLoading(true)
    const params = { page, size: 12, sortBy, direction }
    if (keyword)    params.keyword    = keyword
    if (categoryId) params.categoryId = categoryId

    api.get('/products', { params })
      .then((res) => {
        setProducts(res.data.content)
        setTotalPages(res.data.totalPages)
        setTotalItems(res.data.totalElements)
      })
      .finally(() => setLoading(false))
  }, [keyword, categoryId, sortBy, direction, page])

  useEffect(() => { fetchProducts() }, [fetchProducts])

  useEffect(() => {
    api.get('/categories').then((res) => setCategories(res.data))
  }, [])

  const setParam = (key, value) => {
    const next = new URLSearchParams(searchParams)
    if (value) next.set(key, value); else next.delete(key)
    next.set('page', '0') // reset to first page on filter change
    setSearchParams(next)
  }

  const setPage = (p) => {
    const next = new URLSearchParams(searchParams)
    next.set('page', String(p))
    setSearchParams(next)
  }

  return (
    <div className="products-page">
      <div className="products-container">

        {/* Sidebar Filters */}
        <aside className="sidebar">
          <h3>Filters</h3>

          <div className="filter-group">
            <label>Category</label>
            <select value={categoryId} onChange={(e) => setParam('categoryId', e.target.value)}>
              <option value="">All Categories</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>

          <div className="filter-group">
            <label>Sort By</label>
            <select value={sortBy} onChange={(e) => setParam('sortBy', e.target.value)}>
              <option value="id">Newest</option>
              <option value="price">Price</option>
              <option value="name">Name</option>
            </select>
          </div>

          <div className="filter-group">
            <label>Order</label>
            <select value={direction} onChange={(e) => setParam('direction', e.target.value)}>
              <option value="asc">Ascending</option>
              <option value="desc">Descending</option>
            </select>
          </div>

          <button className="btn-clear" onClick={() => setSearchParams({})}>
            Clear Filters
          </button>
        </aside>

        {/* Main content */}
        <main className="products-main">
          {/* Search bar */}
          <div className="search-bar">
            <input
              type="text"
              placeholder="Search products..."
              defaultValue={keyword}
              onKeyDown={(e) => {
                if (e.key === 'Enter') setParam('keyword', e.target.value)
              }}
            />
            <button onClick={(e) => setParam('keyword', e.target.previousSibling.value)}>
              🔍 Search
            </button>
          </div>

          <div className="results-info">
            {loading ? 'Loading...' : `${totalItems} products found`}
          </div>

          {/* Product Grid */}
          {loading ? (
            <div className="loading-grid">
              {Array(8).fill(0).map((_, i) => <div key={i} className="skeleton-card" />)}
            </div>
          ) : products.length === 0 ? (
            <div className="empty-state">
              <p>😕 No products found. Try a different search.</p>
            </div>
          ) : (
            <div className="products-grid">
              {products.map((product) => (
                <div key={product.id} className="product-card">
                  <Link to={`/products/${product.id}`} className="product-card-main">
                    <div className="product-img">
                      {product.imageUrl
                        ? <img src={product.imageUrl} alt={product.name} />
                        : <div className="img-placeholder">📦</div>
                      }
                    </div>
                    <div className="product-info">
                      <span className="product-category">{product.categoryName}</span>
                      <h4 className="product-name">{product.name}</h4>
                      <div className="product-footer">
                        <span className="product-price">₹{formatPrice(product.price)}</span>
                        <span className={`product-stock ${product.stockQuantity === 0 ? 'out' : ''}`}>
                          {product.stockQuantity === 0 ? 'Out of stock' : `${product.stockQuantity} left`}
                        </span>
                      </div>
                    </div>
                  </Link>
                  {product.sellerId && (
                    <Link to={`/stores/${product.sellerId}`} className="product-store-link">
                      Sold by: {product.sellerStoreName}
                    </Link>
                  )}
                </div>
              ))}
            </div>
          )}

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="pagination">
              <button onClick={() => setPage(page - 1)} disabled={page === 0}>← Prev</button>
              {Array.from({ length: totalPages }, (_, i) => (
                <button
                  key={i}
                  className={i === page ? 'active' : ''}
                  onClick={() => setPage(i)}
                >
                  {i + 1}
                </button>
              ))}
              <button onClick={() => setPage(page + 1)} disabled={page === totalPages - 1}>Next →</button>
            </div>
          )}
        </main>
      </div>
    </div>
  )
}

