import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import api from '../../api/axios'
import { formatPrice } from '../../utils/format'
import './AdminOrderDetailPage.css'

const STATUS_TRANSITIONS = {
  CONFIRMED: ['CONFIRMED', 'SHIPPED', 'CANCELLED'],
  SHIPPED: ['SHIPPED', 'DELIVERED'],
  DELIVERED: ['DELIVERED'],
  CANCELLED: ['CANCELLED'],
}

export default function AdminOrderDetailPage() {
  const { orderNumber } = useParams()
  const [order, setOrder] = useState(null)
  const [bcTx, setBcTx] = useState(null)
  const [verification, setVerification] = useState(null)
  const [loading, setLoading] = useState(true)
  const [updating, setUpdating] = useState(false)
  const [retrying, setRetrying] = useState(false)
  const [verifying, setVerifying] = useState(false)

  const fetchOrderData = () => {
    setLoading(true)
    Promise.allSettled([
      api.get(`/admin/orders/${orderNumber}`),
      api.get(`/admin/blockchain/orders/${orderNumber}`),
    ])
      .then(([orderRes, bcRes]) => {
        if (orderRes.status === 'fulfilled') {
          setOrder(orderRes.value.data)
        }
        if (bcRes.status === 'fulfilled') {
          setBcTx(bcRes.value.data)
        }
      })
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    fetchOrderData()
  }, [orderNumber])

  const handleStatusChange = async (newStatus) => {
    setUpdating(true)
    try {
      const res = await api.patch(`/admin/orders/${orderNumber}/status`, { status: newStatus })
      setOrder(res.data)
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update order status')
    } finally {
      setUpdating(false)
    }
  }

  const handleVerifyBlockchain = async () => {
    setVerifying(true)
    try {
      const res = await api.get(`/admin/blockchain/orders/${orderNumber}/verify`)
      setVerification(res.data)
    } catch (err) {
      alert(err.response?.data?.message || 'Blockchain verification check failed')
    } finally {
      setVerifying(false)
    }
  }

  const handleRetryBlockchain = async () => {
    setRetrying(true)
    try {
      const res = await api.post(`/admin/blockchain/orders/${orderNumber}/retry`)
      setBcTx(res.data)
      alert('Blockchain recording job triggered!')
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to trigger blockchain retry')
    } finally {
      setRetrying(false)
    }
  }

  if (loading) return <div className="admin-detail-loading">Loading order details...</div>
  if (!order) return <div className="admin-detail-loading">Order not found.</div>

  return (
    <div className="admin-order-detail-page">
      <div className="admin-order-container">
        <Link to="/admin/orders" className="back-link">← All Orders</Link>

        <div className="order-main-card">
          <div className="order-hero-bar">
            <div>
              <span className="order-tag">ORDER DETAILS</span>
              <h1>{order.orderNumber}</h1>
              <p className="order-meta-date">
                Placed on {new Date(order.createdAt).toLocaleString('en-IN')}
              </p>
            </div>

            <div className="status-controller">
              <label>Update Status:</label>
              <select
                value={order.status}
                disabled={updating}
                onChange={(e) => handleStatusChange(e.target.value)}
              >
                {STATUS_TRANSITIONS[order.status].map((s) => (
                  <option key={s} value={s}>{s}</option>
                ))}
              </select>
            </div>
          </div>

          <div className="order-two-col">
            {/* Left: Items list */}
            <div className="col-left">
              <h3>Items Ordered ({order.totalItems})</h3>
              <div className="items-table">
                {order.items?.map((item) => (
                  <div key={item.productId} className="item-row">
                    <div>
                      <strong>{item.productName}</strong>
                      <span className="unit-cost">₹{formatPrice(item.unitPrice)} × {item.quantity}</span>
                    </div>
                    <div className="item-sub">
                      ₹{formatPrice(item.subtotal)}
                    </div>
                  </div>
                ))}
              </div>

              <div className="order-cost-breakdown">
                <div className="cost-line"><span>Subtotal:</span> <span>₹{formatPrice(order.subtotal)}</span></div>
                <div className="cost-line"><span>Shipping Fee:</span> <span>₹{formatPrice(order.shippingFee)}</span></div>
                <div className="cost-line total"><span>Total Amount:</span> <span>₹{formatPrice(order.totalAmount)}</span></div>
              </div>
            </div>

            {/* Right: Customer & Shipping info */}
            <div className="col-right">
              <div className="customer-info-box">
                <h4>Customer Details</h4>
                <p><strong>Name:</strong> {order.customerName}</p>
                <p><strong>Email:</strong> {order.customerEmail}</p>
                <p><strong>Payment Method:</strong> {order.paymentMethod}</p>
              </div>

              <div className="shipping-info-box">
                <h4>Shipping Address</h4>
                <p><strong>Recipient:</strong> {order.shippingName}</p>
                <p><strong>Phone:</strong> {order.shippingPhone}</p>
                <p>{order.shippingAddress}</p>
                <p>{order.shippingCity} - {order.shippingPostalCode}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Blockchain Panel */}
        <div className="blockchain-admin-card">
          <div className="bc-card-header">
            <div>
              <h3>⛓️ Blockchain Order Registry Record</h3>
              <p>Cryptographic fingerprint and Ethereum transaction status</p>
            </div>
            <div className="bc-actions">
              <button
                type="button"
                className="btn-bc-verify"
                disabled={verifying}
                onClick={handleVerifyBlockchain}
              >
                {verifying ? 'Verifying...' : 'Verify on Node'}
              </button>
              <button
                type="button"
                className="btn-bc-retry"
                disabled={retrying}
                onClick={handleRetryBlockchain}
              >
                {retrying ? 'Retrying...' : 'Anchor / Retry'}
              </button>
            </div>
          </div>

          {bcTx ? (
            <div className="bc-details-grid">
              <div className="bc-data-item">
                <label>Status</label>
                <span className={`bc-badge ${bcTx.status?.toLowerCase()}`}>{bcTx.status}</span>
              </div>
              <div className="bc-data-item">
                <label>Order Hash (SHA-256)</label>
                <code>{bcTx.orderHash || 'Pending calculation'}</code>
              </div>
              <div className="bc-data-item">
                <label>Transaction Hash</label>
                <code>{bcTx.transactionHash || 'Not submitted yet'}</code>
              </div>
              <div className="bc-data-item">
                <label>Block Number</label>
                <span>{bcTx.blockNumber ?? '—'}</span>
              </div>
              {bcTx.errorMessage && (
                <div className="bc-data-item error-span">
                  <label>Error Note</label>
                  <span className="bc-err">{bcTx.errorMessage}</span>
                </div>
              )}
            </div>
          ) : (
            <div className="bc-empty-notice">
              No blockchain transaction entity recorded for this order yet. Click "Anchor / Retry" to submit to the node.
            </div>
          )}

          {verification && (
            <div className={`verification-pop-alert ${verification.verified ? 'valid' : 'invalid'}`}>
              <strong>{verification.verified ? '✓ Integrity Verified!' : '✕ Integrity Verification Failed'}</strong>
              <p>{verification.statusMessage}</p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

