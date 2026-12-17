import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'
import { formatPrice } from '../utils/format'
import './OrdersPage.css'

const STATUS_COLOR = {
  CONFIRMED:  '#3498db',
  SHIPPED:    '#9b59b6',
  DELIVERED:  '#27ae60',
  CANCELLED:  '#e74c3c',
}

export default function OrdersPage() {
  const [orders, setOrders]   = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage]       = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  useEffect(() => {
    setLoading(true)
    api.get('/orders', { params: { page, size: 10 } })
      .then((r) => {
        setOrders(r.data.content)
        setTotalPages(r.data.totalPages)
      })
      .finally(() => setLoading(false))
  }, [page])

  if (loading) return <div className="orders-loading">Loading orders...</div>

  return (
    <div className="orders-page">
      <div className="orders-container">
        <h1>📦 My Orders</h1>

        {orders.length === 0 ? (
          <div className="orders-empty">
            <div className="empty-icon">📭</div>
            <h3>No orders yet</h3>
            <p>Your placed orders will appear here.</p>
            <Link to="/products" className="btn-shop-now">Start Shopping</Link>
          </div>
        ) : (
          <>
            <div className="orders-list">
              {orders.map((order) => (
                <Link
                  to={`/orders/${order.orderNumber}`}
                  key={order.orderNumber}
                  className="order-card"
                >
                  <div className="order-card-left">
                    <div className="order-number">{order.orderNumber}</div>
                    <div className="order-date">
                      {new Date(order.createdAt).toLocaleDateString('en-IN', {
                        day: '2-digit', month: 'short', year: 'numeric',
                      })}
                    </div>
                    <div className="order-items-count">{order.totalItems} item{order.totalItems > 1 ? 's' : ''}</div>
                  </div>
                  <div className="order-card-right">
                    <span
                      className="order-status"
                      style={{ background: STATUS_COLOR[order.status] ?? '#888' }}
                    >
                      {order.status}
                    </span>
                    <div className="order-amount">₹{formatPrice(order.totalAmount)}</div>
                    <span className="order-view">View →</span>
                  </div>
                </Link>
              ))}
            </div>

            {totalPages > 1 && (
              <div className="orders-pagination">
                <button onClick={() => setPage(p => p - 1)} disabled={page === 0}>← Prev</button>
                <span>Page {page + 1} of {totalPages}</span>
                <button onClick={() => setPage(p => p + 1)} disabled={page === totalPages - 1}>Next →</button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}

