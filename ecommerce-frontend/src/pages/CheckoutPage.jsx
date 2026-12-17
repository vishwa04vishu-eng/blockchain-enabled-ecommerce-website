import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'
import './CheckoutPage.css'

const INITIAL = {
  fullName: '', phone: '', addressLine: '',
  city: '', postalCode: '', paymentMethod: 'COD',
}

export default function CheckoutPage() {
  const [cart, setCart]       = useState(null)
  const [form, setForm]       = useState(INITIAL)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [errors, setErrors]   = useState({})
  const navigate              = useNavigate()

  useEffect(() => {
    api.get('/cart')
      .then((r) => {
        if (!r.data.items?.length) navigate('/cart')
        else setCart(r.data)
      })
      .finally(() => setLoading(false))
  }, [navigate])

  const handleChange = (e) =>
    setForm((f) => ({ ...f, [e.target.name]: e.target.value }))

  const validate = () => {
    const e = {}
    if (!form.fullName.trim())    e.fullName    = 'Full name is required'
    if (!form.phone.trim())       e.phone       = 'Phone is required'
    if (!form.addressLine.trim()) e.addressLine = 'Address is required'
    if (!form.city.trim())        e.city        = 'City is required'
    if (!form.postalCode.trim())  e.postalCode  = 'Postal code is required'
    return e
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    const errs = validate()
    if (Object.keys(errs).length) { setErrors(errs); return }
    setSubmitting(true)
    try {
      const res = await api.post('/orders/checkout', form)
      const orderNum = res.data.orderNumber
      // Use encodeURIComponent to safely handle dashes/special chars in URL
      navigate(`/orders/${encodeURIComponent(orderNum)}`, { state: { fresh: true } })
    } catch (err) {
      const resp = err.response?.data
      if (resp?.details) {
        setErrors({ ...resp.details, global: 'Please fix the errors below.' })
      } else {
        setErrors({ global: resp?.message || 'Checkout failed. Please try again.' })
      }
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <div className="checkout-loading">Loading...</div>
  if (!cart)   return null

  return (
    <div className="checkout-page">
      <div className="checkout-container">
        <h1>Checkout</h1>

        <div className="checkout-layout">
          {/* Form */}
          <form className="checkout-form" onSubmit={handleSubmit}>
            <h3>📦 Shipping Details</h3>

            {errors.global && <div className="form-error-banner">{errors.global}</div>}

            <div className="form-group">
              <label>Full Name</label>
              <input name="fullName" value={form.fullName} onChange={handleChange} placeholder="Vishwa A" />
              {errors.fullName && <span className="field-error">{errors.fullName}</span>}
            </div>

            <div className="form-group">
              <label>Phone</label>
              <input name="phone" value={form.phone} onChange={handleChange} placeholder="9876543210" />
              {errors.phone && <span className="field-error">{errors.phone}</span>}
            </div>

            <div className="form-group">
              <label>Address</label>
              <input name="addressLine" value={form.addressLine} onChange={handleChange} placeholder="123 Main Street" />
              {errors.addressLine && <span className="field-error">{errors.addressLine}</span>}
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>City</label>
                <input name="city" value={form.city} onChange={handleChange} placeholder="Chennai" />
                {errors.city && <span className="field-error">{errors.city}</span>}
              </div>
              <div className="form-group">
                <label>Postal Code</label>
                <input name="postalCode" value={form.postalCode} onChange={handleChange} placeholder="600001" />
                {errors.postalCode && <span className="field-error">{errors.postalCode}</span>}
              </div>
            </div>

            <h3>💳 Payment Method</h3>
            <div className="payment-options">
              {['COD', 'DEMO_ONLINE'].map((method) => (
                <label key={method} className={`payment-option ${form.paymentMethod === method ? 'selected' : ''}`}>
                  <input
                    type="radio"
                    name="paymentMethod"
                    value={method}
                    checked={form.paymentMethod === method}
                    onChange={handleChange}
                  />
                  <span className="payment-icon">{method === 'COD' ? '💵' : '💳'}</span>
                  <div>
                    <strong>{method === 'COD' ? 'Cash on Delivery' : 'Demo Online Payment'}</strong>
                    <small>{method === 'COD' ? 'Pay when your order arrives' : 'Simulated online payment'}</small>
                  </div>
                </label>
              ))}
            </div>

            <button type="submit" className="btn-place-order" disabled={submitting}>
              {submitting ? 'Placing Order...' : '✅ Place Order'}
            </button>
          </form>

          {/* Order summary */}
          <div className="checkout-summary">
            <h3>Order Summary</h3>
            {cart.items.map((item) => (
              <div key={item.productId} className="checkout-item">
                <span className="checkout-item-name">{item.productName} × {item.quantity}</span>
                <span>₹{Number(item.subtotal || 0).toFixed(2)}</span>
              </div>
            ))}
            <div className="checkout-divider" />
            <div className="checkout-total">
              <span>Total</span>
              <span>₹{Number(cart.subtotal || 0).toFixed(2)}</span>
            </div>
            <div className="blockchain-note">
              ⛓️ Your order will be recorded on the blockchain for verification
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
