import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import api from '../api/axios'
import './SellerProductFormPage.css'

const EMPTY_FORM = { name: '', description: '', price: '', stockQuantity: '', imageUrl: '' }

export default function SellerProductFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = Boolean(id)
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [loading, setLoading] = useState(isEdit)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    const requests = [api.get('/seller/profile')]
    if (isEdit) requests.push(api.get(`/seller/products/${id}`))
    Promise.all(requests)
      .then(([profileResponse, productResponse]) => {
        setProfile(profileResponse.data)
        if (productResponse) {
          const product = productResponse.data
          setForm({
            name: product.name,
            description: product.description || '',
            price: product.price,
            stockQuantity: product.stockQuantity,
            imageUrl: product.imageUrl || '',
          })
        }
      })
      .catch((requestError) => setError(requestError.response?.data?.message || 'Could not load product form.'))
      .finally(() => setLoading(false))
  }, [id, isEdit])

  const handleChange = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSaving(true)
    const payload = {
      name: form.name.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      imageUrl: form.imageUrl.trim() || null,
    }
    try {
      if (isEdit) await api.put(`/seller/products/${id}`, payload)
      else await api.post('/seller/products', payload)
      navigate('/seller/dashboard')
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Product could not be saved.')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <p className="seller-form-state">Loading product...</p>

  return (
    <main className="seller-product-form-page">
      <Link to="/seller/dashboard" className="seller-form-back">← Seller dashboard</Link>
      <header><p className="store-eyebrow">{profile?.storeName}</p><h1>{isEdit ? 'Edit product' : 'Add a product'}</h1></header>
      {error && <p className="seller-form-error" role="alert">{error}</p>}
      <form className="seller-product-form" onSubmit={handleSubmit}>
        <label>Product name<input name="name" value={form.name} onChange={handleChange} required maxLength={150} /></label>
        <div className="seller-form-row">
          <label>Price<input name="price" type="number" min="0.01" step="0.01" value={form.price} onChange={handleChange} required /></label>
          <label>Stock quantity<input name="stockQuantity" type="number" min="0" step="1" value={form.stockQuantity} onChange={handleChange} required /></label>
        </div>
        <label>Category <span className="seller-locked-category">{profile?.categoryName} · locked</span></label>
        <label>Image URL<input name="imageUrl" type="url" maxLength={500} value={form.imageUrl} onChange={handleChange} /></label>
        <label>Description<textarea name="description" rows="5" maxLength={2000} value={form.description} onChange={handleChange} /></label>
        <div className="seller-form-actions">
          <button type="submit" disabled={saving}>{saving ? 'Saving...' : isEdit ? 'Save changes' : 'Create product'}</button>
          <Link to="/seller/dashboard">Cancel</Link>
        </div>
      </form>
    </main>
  )
}