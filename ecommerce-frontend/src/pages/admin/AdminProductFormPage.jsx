import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import api from '../../api/axios'
import './AdminProductFormPage.css'

export default function AdminProductFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = Boolean(id)

  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(isEdit)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  const [form, setForm] = useState({
    name: '',
    description: '',
    price: '',
    stockQuantity: '',
    categoryId: '',
    imageUrl: '',
  })

  // Category quick-add state
  const [showAddCat, setShowAddCat] = useState(false)
  const [newCatName, setNewCatName] = useState('')
  const [newCatDesc, setNewCatDesc] = useState('')

  useEffect(() => {
    api.get('/categories')
      .then((res) => setCategories(res.data))
      .catch(() => {})

    if (isEdit) {
      api.get(`/products/${id}`)
        .then((res) => {
          const p = res.data
          setForm({
            name: p.name || '',
            description: p.description || '',
            price: p.price ?? '',
            stockQuantity: p.stockQuantity ?? '',
            categoryId: p.categoryId ?? '',
            imageUrl: p.imageUrl || '',
          })
        })
        .catch((err) => setError(err.response?.data?.message || 'Failed to fetch product'))
        .finally(() => setLoading(false))
    }
  }, [id, isEdit])

  const handleChange = (e) => {
    const { name, value } = e.target
    setForm((prev) => ({ ...prev, [name]: value }))
  }

  const handleAddCategory = async (e) => {
    e.preventDefault()
    if (!newCatName.trim()) return
    try {
      const res = await api.post('/categories', {
        name: newCatName.trim(),
        description: newCatDesc.trim(),
      })
      setCategories((prev) => [...prev, res.data])
      setForm((prev) => ({ ...prev, categoryId: res.data.id }))
      setNewCatName('')
      setNewCatDesc('')
      setShowAddCat(false)
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to create category')
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSubmitting(true)

    const payload = {
      name: form.name.trim(),
      description: form.description.trim(),
      price: parseFloat(form.price),
      stockQuantity: parseInt(form.stockQuantity, 10),
      categoryId: parseInt(form.categoryId, 10),
      imageUrl: form.imageUrl.trim() || null,
    }

    try {
      if (isEdit) {
        await api.put(`/products/${id}`, payload)
      } else {
        await api.post('/products', payload)
      }
      navigate('/admin/products')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save product')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <div className="form-loading">Loading product data...</div>

  return (
    <div className="admin-product-form-page">
      <div className="admin-form-container">
        <Link to="/admin/products" className="back-link">← Back to Products</Link>
        <h1>{isEdit ? 'Edit Product' : 'Create New Product'}</h1>

        {error && <div className="error-banner">{error}</div>}

        <form onSubmit={handleSubmit} className="product-form-card">
          <div className="form-group">
            <label>Product Name *</label>
            <input
              type="text"
              name="name"
              required
              placeholder="e.g. Mechanical Wireless Keyboard"
              value={form.name}
              onChange={handleChange}
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label>Price (₹) *</label>
              <input
                type="number"
                name="price"
                step="0.01"
                min="0.01"
                required
                placeholder="2499.00"
                value={form.price}
                onChange={handleChange}
              />
            </div>
            <div className="form-group">
              <label>Initial Stock *</label>
              <input
                type="number"
                name="stockQuantity"
                min="0"
                required
                placeholder="50"
                value={form.stockQuantity}
                onChange={handleChange}
              />
            </div>
          </div>

          <div className="form-group">
            <div className="label-with-action">
              <label>Category *</label>
              <button
                type="button"
                className="btn-text-link"
                onClick={() => setShowAddCat(!showAddCat)}
              >
                {showAddCat ? 'Cancel' : '+ New Category'}
              </button>
            </div>

            {showAddCat && (
              <div className="mini-cat-creator">
                <input
                  type="text"
                  placeholder="Category Name"
                  value={newCatName}
                  onChange={(e) => setNewCatName(e.target.value)}
                />
                <input
                  type="text"
                  placeholder="Short Description (optional)"
                  value={newCatDesc}
                  onChange={(e) => setNewCatDesc(e.target.value)}
                />
                <button type="button" onClick={handleAddCategory} className="btn-mini-save">
                  Save Category
                </button>
              </div>
            )}

            <select
              name="categoryId"
              required
              value={form.categoryId}
              onChange={handleChange}
            >
              <option value="">Select a category</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label>Image URL</label>
            <input
              type="url"
              name="imageUrl"
              placeholder="https://images.unsplash.com/..."
              value={form.imageUrl}
              onChange={handleChange}
            />
            {form.imageUrl && (
              <div className="image-preview-box">
                <img src={form.imageUrl} alt="Preview" onError={(e) => (e.target.style.display = 'none')} />
              </div>
            )}
          </div>

          <div className="form-group">
            <label>Description</label>
            <textarea
              name="description"
              rows="5"
              placeholder="Enter product details, specifications, etc."
              value={form.description}
              onChange={handleChange}
            />
          </div>

          <div className="form-actions">
            <button type="submit" className="btn-submit-product" disabled={submitting}>
              {submitting ? 'Saving...' : isEdit ? 'Update Product' : 'Create Product'}
            </button>
            <Link to="/admin/products" className="btn-cancel-link">
              Cancel
            </Link>
          </div>
        </form>
      </div>
    </div>
  )
}

