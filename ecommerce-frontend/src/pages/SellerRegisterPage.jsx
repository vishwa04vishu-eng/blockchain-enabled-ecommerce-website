import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../api/axios'
import './AuthPages.css'

export default function SellerRegisterPage() {
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState({
    name: '', email: '', password: '', storeName: '', description: '', phone: '', categoryId: '',
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { user, refreshUser } = useAuth()
  const navigate = useNavigate()
  const isCustomer = user?.role === 'CUSTOMER'

  useEffect(() => {
    if (user?.role === 'SELLER') navigate('/seller/dashboard', { replace: true })
    if (user?.role === 'ADMIN') navigate('/admin', { replace: true })
  }, [user, navigate])

  useEffect(() => {
    api.get('/categories')
      .then((response) => setCategories(response.data))
      .catch(() => setError('Could not load product categories. Please refresh the page.'))
  }, [])

  const handleChange = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const storeDetails = {
        storeName: form.storeName.trim(),
        description: form.description.trim(),
        phone: form.phone.trim(),
        categoryId: Number(form.categoryId),
      }
      if (isCustomer) {
        await api.post('/auth/become-seller', storeDetails)
        await refreshUser()
        navigate('/seller/dashboard')
      } else {
        await api.post('/auth/register/seller', {
          ...storeDetails,
          name: form.name.trim(),
          email: form.email.trim(),
          password: form.password,
        })
        navigate('/login', { state: { sellerRegistered: true } })
      }
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Seller registration failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-header">
          <h2>Open your ShopChain store</h2>
          <p>{isCustomer
            ? 'Your account will become a seller account. Choose the category for your store.'
            : 'Choose your specialty; your products will use this category.'}</p>
        </div>
        {error && <div className="auth-error">{error}</div>}
        <form onSubmit={handleSubmit} className="auth-form">
          {isCustomer ? (
            <p className="seller-account-note">Seller account: <strong>{user.name}</strong> · {user.email}</p>
          ) : (
            <>
              <div className="form-group">
                <label htmlFor="seller-name">Full Name</label>
                <input id="seller-name" name="name" value={form.name} onChange={handleChange} required maxLength={100} />
              </div>
              <div className="form-group">
                <label htmlFor="seller-email">Email</label>
                <input id="seller-email" name="email" type="email" value={form.email} onChange={handleChange} required maxLength={150} />
              </div>
              <div className="form-group">
                <label htmlFor="seller-password">Password (at least 8 characters)</label>
                <input id="seller-password" name="password" type="password" value={form.password} onChange={handleChange} required minLength={8} maxLength={72} />
              </div>
            </>
          )}
          <div className="form-group">
            <label htmlFor="store-name">Store / Brand Name</label>
            <input id="store-name" name="storeName" value={form.storeName} onChange={handleChange} required maxLength={120} />
          </div>
          <div className="form-group">
            <label htmlFor="seller-category">Product Specialty</label>
            <select id="seller-category" name="categoryId" value={form.categoryId} onChange={handleChange} required>
              <option value="">Select your product specialty</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>{category.name}</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label htmlFor="seller-phone">Phone</label>
            <input id="seller-phone" name="phone" type="tel" value={form.phone} onChange={handleChange} required maxLength={20} />
          </div>
          <div className="form-group">
            <label htmlFor="seller-description">Store Description</label>
            <textarea id="seller-description" name="description" value={form.description} onChange={handleChange} rows="4" maxLength={1000} />
          </div>
          <button type="submit" className="auth-btn" disabled={loading || categories.length === 0}>
            {loading ? 'Creating store...' : isCustomer ? 'Become a Seller' : 'Create Seller Account'}
          </button>
        </form>
        <p className="auth-footer">Already registered? <Link to="/login">Login</Link></p>
      </div>
    </div>
  )
}