import { useEffect, useState, useCallback } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/axios'
import { formatPrice } from '../../utils/format'
import './AdminOrdersPage.css'

const STATUS_OPTIONS = ['ALL', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED']

const STATUS_COLOR = {
  CONFIRMED: '#3498db',
  SHIPPED: '#9b59b6',
  DELIVERED: '#27ae60',
  CANCELLED: '#e74c3c',
}

const STATUS_TRANSITIONS = {
  CONFIRMED: ['CONFIRMED', 'SHIPPED', 'CANCELLED'],
  SHIPPED: ['SHIPPED', 'DELIVERED'],
  DELIVERED: ['DELIVERED'],
  CANCELLED: ['CANCELLED'],
}

export default function AdminOrdersPage() {
  const [orders, setOrders] = useState([])
  const [status, setStatus] = useState('ALL')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)

  const fetchOrders = useCallback(() => {
    setLoading(true)
    const params = { page, size: 10 }
    if (status !== 'ALL') {
      params.status = status
    }

    api.get('/admin/orders', { params })
      .then((res) => {
        setOrders(res.data.content)
        setTotalPages(res.data.totalPages)
      })
      .finally(() => setLoading(false))
  }, [status, page])

  useEffect(() => {
    fetchOrders()
  }, [fetchOrders])

  const handleQuickStatusChange = async (orderNumber, newStatus) => {
    try {
      await api.patch(`/admin/orders/${orderNumber}/status`, { status: newStatus })
      fetchOrders()
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update order status')
    }
  }

  return (
    <div className="admin-orders-page">
      <div className="admin-orders-container">
        <div className="admin-page-header">
          <div>
            <Link to="/admin" className="back-link">← Dashboard</Link>
            <h1>Orders Management</h1>
          </div>
        </div>

        {/* Status Filters */}
        <div className="status-filter-pills">
          {STATUS_OPTIONS.map((opt) => (
            <button
              key={opt}
              className={`pill-btn ${status === opt ? 'active' : ''}`}
              onClick={() => {
                setStatus(opt)
                setPage(0)
              }}
            >
              {opt}
            </button>
          ))}
        </div>

        {/* Orders Table */}
        <div className="admin-table-card">
          {loading ? (
            <div className="admin-loading-row">Loading orders...</div>
          ) : orders.length === 0 ? (
            <div className="admin-empty-row">No orders found for status: {status}</div>
          ) : (
            <div className="table-responsive">
              <table className="orders-table">
                <thead>
                  <tr>
                    <th>Order #</th>
                    <th>Date</th>
                    <th>Customer</th>
                    <th>Items</th>
                    <th>Total</th>
                    <th>Status</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {orders.map((o) => (
                    <tr key={o.orderNumber}>
                      <td>
                        <Link to={`/admin/orders/${o.orderNumber}`} className="order-link">
                          {o.orderNumber}
                        </Link>
                      </td>
                      <td>
                        {new Date(o.createdAt).toLocaleDateString('en-IN', {
                          day: '2-digit',
                          month: 'short',
                          year: 'numeric',
                        })}
                      </td>
                      <td>{o.customerName}</td>
                      <td>{o.totalItems}</td>
                      <td>
                        <strong>₹{formatPrice(o.totalAmount)}</strong>
                      </td>
                      <td>
                        <select
                          className="status-selector"
                          value={o.status}
                          style={{
                            borderColor: STATUS_COLOR[o.status] || '#ccc',
                            color: STATUS_COLOR[o.status] || '#333',
                          }}
                          onChange={(e) => handleQuickStatusChange(o.orderNumber, e.target.value)}
                        >
                          {STATUS_TRANSITIONS[o.status].map((s) => (
                            <option key={s} value={s}>
                              {s}
                            </option>
                          ))}
                        </select>
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        <Link to={`/admin/orders/${o.orderNumber}`} className="view-detail-btn">
                          Details →
                        </Link>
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
              <button
                onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                disabled={page === totalPages - 1}
              >
                Next →
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

