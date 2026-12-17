import { useEffect, useState } from 'react'
import { useParams, useLocation, useNavigate, Link } from 'react-router-dom'
import api from '../api/axios'
import './OrderDetailPage.css'

const STATUS_STEPS = ['CONFIRMED', 'SHIPPED', 'DELIVERED']
const STATUS_COLOR = {
  CONFIRMED: '#3498db',
  SHIPPED: '#9b59b6',   DELIVERED: '#27ae60', CANCELLED: '#e74c3c',
}

function safe(n) {
  return typeof n === 'number' ? n.toFixed(2) : Number(n || 0).toFixed(2)
}

export default function OrderDetailPage() {
  const { orderNumber } = useParams()
  const location        = useLocation()
  const navigate        = useNavigate()

  const [order, setOrder]       = useState(null)
  const [loading, setLoading]   = useState(true)
  const [error, setError]       = useState(null)
  const [cancelling, setCancelling] = useState(false)
  const isFresh = location.state?.fresh

  useEffect(() => {
    setLoading(true)
    setError(null)
    api.get(`/orders/${encodeURIComponent(orderNumber)}`)
      .then((r) => setOrder(r.data))
      .catch((err) => {
        console.error('Failed to load order:', err)
        setError(err.response?.data?.message || 'Could not load this order.')
      })
      .finally(() => setLoading(false))
  }, [orderNumber])

  const handleCancel = async () => {
    if (!window.confirm('Cancel this order?')) return
    setCancelling(true)
    try {
      const r = await api.post(`/orders/${encodeURIComponent(orderNumber)}/cancel`)
      setOrder(r.data)
    } catch (err) {
      alert(err.response?.data?.message || 'Could not cancel order.')
    } finally {
      setCancelling(false)
    }
  }

  if (loading) {
    return <div className="order-detail-loading">Loading order...</div>
  }

  if (error || !order) {
    return (
      <div className="order-detail-page">
        <div className="order-detail-container" style={{ textAlign: 'center', padding: '5rem' }}>
          <h2>😕 {error || 'Order not found'}</h2>
          <p style={{ color: '#888', marginBottom: '1.5rem' }}>Order: {orderNumber}</p>
          <Link to="/orders" className="btn-back-orders" style={{ fontSize: '1rem' }}>← Back to My Orders</Link>
        </div>
      </div>
    )
  }

  const items = order.items || []
  const stepIdx = STATUS_STEPS.indexOf(order.status)
  const isCancelled = order.status === 'CANCELLED'

  return (
    <div className="order-detail-page">
      <div className="order-detail-container">

        {/* Success banner for fresh orders */}
        {isFresh && (
          <div className="order-success-banner">
            🎉 Order placed successfully! Your order is confirmed.
          </div>
        )}

        {/* Header */}
        <div className="order-detail-header">
          <div>
            <h1>{order.orderNumber}</h1>
            <span className="order-date">
              Placed on {order.createdAt
                ? new Date(order.createdAt).toLocaleDateString('en-IN', {
                    day: '2-digit', month: 'long', year: 'numeric',
                  })
                : '—'}
            </span>
          </div>
          <span className="order-status-badge" style={{ background: STATUS_COLOR[order.status] ?? '#888' }}>
            {order.status}
          </span>
        </div>

        {/* Progress bar (not shown for cancelled) */}
        {!isCancelled && (
          <div className="order-progress">
            {STATUS_STEPS.map((step, i) => (
              <div key={step} className={`progress-step ${i <= stepIdx ? 'done' : ''}`}>
                <div className="step-dot">{i < stepIdx ? '✓' : i + 1}</div>
                <span>{step}</span>
                {i < STATUS_STEPS.length - 1 && <div className={`step-line ${i < stepIdx ? 'done' : ''}`} />}
              </div>
            ))}
          </div>
        )}

        <div className="order-detail-body">
          {/* Items */}
          <div className="order-items-section">
            <h3>Items Ordered</h3>
            {items.length === 0 && <p style={{ color: '#888' }}>No items found</p>}
            {items.map((item, idx) => (
              <div key={item.productId ?? idx} className="order-item-row">
                <div className="order-item-info">
                  <Link to={`/products/${item.productId}`} className="order-item-name">
                    {item.productName}
                  </Link>
                  <span className="order-item-unit">₹{safe(item.unitPrice)} × {item.quantity}</span>
                </div>
                <span className="order-item-total">₹{safe(item.subtotal)}</span>
              </div>
            ))}

            <div className="order-price-breakdown">
              <div className="price-row"><span>Subtotal</span><span>₹{safe(order.subtotal)}</span></div>
              <div className="price-row"><span>Shipping</span><span>₹{safe(order.shippingFee)}</span></div>
              <div className="price-row total"><span>Total</span><span>₹{safe(order.totalAmount)}</span></div>
            </div>
          </div>

          {/* Right column */}
          <div className="order-detail-sidebar">
            {/* Shipping info */}
            <div className="info-card">
              <h4>📦 Shipping Address</h4>
              <p><strong>{order.shippingName || '—'}</strong></p>
              <p>{order.shippingPhone || '—'}</p>
              <p>{order.shippingAddress || '—'}</p>
              <p>{order.shippingCity || '—'} – {order.shippingPostalCode || '—'}</p>
            </div>

            {/* Payment */}
            <div className="info-card">
              <h4>💳 Payment</h4>
              <p>{order.paymentMethod === 'COD' ? 'Cash on Delivery' : 'Demo Online Payment'}</p>
            </div>

            {/* Actions */}
            <div className="order-actions">
              <Link to={`/orders/${encodeURIComponent(orderNumber)}/verify`} className="btn-verify">
                ⛓️ Verify on Blockchain
              </Link>
              {order.cancellable && (
                <button className="btn-cancel" onClick={handleCancel} disabled={cancelling}>
                  {cancelling ? 'Cancelling...' : '✕ Cancel Order'}
                </button>
              )}
              <Link to="/orders" className="btn-back-orders">← All Orders</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
