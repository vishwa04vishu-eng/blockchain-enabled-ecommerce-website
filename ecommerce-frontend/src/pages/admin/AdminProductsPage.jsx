import { useEffect, useState, useCallback } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/axios'
import { formatPrice } from '../../utils/format'
import './AdminProductsPage.css'

export default function AdminProductsPage() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [keyword, setKeyword] = useState('')
  const [categoryId, setCategoryId] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [editingStockId, setEditingStockId] = useState(null)
  const [newStock, setNewStock] = useState('')

  const fetchProducts = useCallback(() => {
    setLoading(true)
    const params = { page, size: 10, sortBy: 'id', direction: 'desc' }
    if (keyword) params.keyword = keyword
    if (categoryId) params.categoryId = categoryId

    api.get('/products', { params })
      .then((res) => {
        setProducts(res.data.content)
        setTotalPages(res.data.totalPages)
      })
      .finally(() => setLoading(false))
  }, [keyword, categoryId, page])

  useEffect(() => {
    fetchProducts()
  }, [fetchProducts])

  useEffect(() => {
    api.get('/categories').then((res) => setCategories(res.data)).catch(() => {})
  }, [])

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Are you sure you want to delete "${name}"?`)) return
    try {
      await api.delete(`/products/${id}`)
      fetchProducts()
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete product')
    }
  }

  const handleStockUpdate = async (id) => {
    const qty = parseInt(newStock, 10)
    if (isNaN(qty) || qty < 0) {
      alert('Please enter a valid stock number >= 0')
      return
    }
    try {
      await api.patch(`/products/${id}/stock`, { stockQuantity: qty })
      setEditingStockId(null)
      fetchProducts()
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update stock')
    }
  }

  return (
    <div className="admin-products-page">
      <div className="admin-products-container">
        <div className="admin-page-header">
          <div>
            <Link to="/admin" className="back-link">← Dashboard</Link>
            <h1>Product Management</h1>
          </div>
          <Link to="/admin/products/new" className="btn-add-product">
            + Add New Product
          </Link>
        </div>

        {/* Filter bar */}
        <div className="admin-filters-bar">
          <input
            type="text"
            placeholder="Search by name or description..."
            value={keyword}
            onChange={(e) => {
              setKeyword(e.target.value)
              setPage(0)
            }}
          />
          <select
            value={categoryId}
            onChange={(e) => {
              setCategoryId(e.target.value)
              setPage(0)
            }}
          >
            <option value="">All Categories</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
        </div>

        {/* Products Table */}
        <div className="admin-table-card">
          {loading ? (
            <div className="admin-loading-row">Loading products...</div>
          ) : products.length === 0 ? (
            <div className="admin-empty-row">No products found.</div>
          ) : (
            <div className="table-responsive">
              <table className="products-table">
                <thead>
                  <tr>
                    <th>Item</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {products.map((p) => (
                    <tr key={p.id}>
                      <td>
                        <div className="product-table-cell">
                          <div className="table-thumb">
                            {p.imageUrl ? (
                              <img src={p.imageUrl} alt={p.name} />
                            ) : (
                              <span>📦</span>
                            )}
                          </div>
                          <div>
                            <strong>{p.name}</strong>
                            <small className="sku-tag">ID: #{p.id}</small>
                          </div>
                        </div>
                      </td>
                      <td>{p.categoryName || '—'}</td>
                      <td>₹{formatPrice(p.price)}</td>
                      <td>
                        {editingStockId === p.id ? (
                          <div className="inline-stock-edit">
                            <input
                              type="number"
                              min="0"
                              value={newStock}
                              onChange={(e) => setNewStock(e.target.value)}
                              autoFocus
                            />
                            <button onClick={() => handleStockUpdate(p.id)} className="btn-save-sm">✓</button>
                            <button onClick={() => setEditingStockId(null)} className="btn-cancel-sm">✕</button>
                          </div>
                        ) : (
                          <div
                            className="stock-click-badge"
                            title="Click to quick-edit stock"
                            onClick={() => {
                              setEditingStockId(p.id)
                              setNewStock(p.stockQuantity)
                            }}
                          >
                            <span className={`stock-pill ${p.stockQuantity === 0 ? 'zero' : p.stockQuantity < 5 ? 'warn' : 'ok'}`}>
                              {p.stockQuantity} in stock ✎
                            </span>
                          </div>
                        )}
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        <div className="actions-cluster">
                          <Link to={`/admin/products/${p.id}/edit`} className="action-btn edit">
                            Edit
                          </Link>
                          <button onClick={() => handleDelete(p.id, p.name)} className="action-btn delete">
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {totalPages > 1 && (
            <div className="admin-pagination">
              <button onClick={() => setPage((p) => Math.max(0, p - 1))} disabled={page === 0}>
                ← Prev
              </button>
              <span>Page {page + 1} of {totalPages}</span>
              <button onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))} disabled={page === totalPages - 1}>
                Next →
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

