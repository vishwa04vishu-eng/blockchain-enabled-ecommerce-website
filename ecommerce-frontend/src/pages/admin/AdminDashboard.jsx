import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/axios'
import { formatPrice } from '../../utils/format'
import './AdminDashboard.css'

const STATUS_COLOR = {
  CONFIRMED: '#3498db',
  SHIPPED: '#9b59b6', DELIVERED: '#27ae60', CANCELLED: '#e74c3c',
}

export default function AdminDashboard() {
  const [data, setData]       = useState(null)
  const [chain, setChain]     = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      api.get('/admin/dashboard'),
      api.get('/admin/blockchain/status'),
    ])
      .then(([dash, bc]) => {
        setData(dash.data)
        setChain(bc.data)
      })
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="admin-loading">Loading dashboard...</div>

  const { stats, recentOrders, lowStockProducts } = data

  return (
    <div className="admin-dashboard">
      <div className="admin-header">
        <h1>🛡️ Admin Dashboard</h1>
        <div className="admin-nav-links">
          <Link to="/admin/products">Manage Products</Link>
          <Link to="/admin/orders">Manage Orders</Link>
          <Link to="/admin/blockchain">Blockchain</Link>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="stats-grid">
        <div className="stat-card blue">
          <div className="stat-icon">📦</div>
          <div className="stat-info">
            <div className="stat-value">{stats.totalOrders}</div>
            <div className="stat-label">Total Orders</div>
          </div>
        </div>
        <div className="stat-card green">
          <div className="stat-icon">💰</div>
          <div className="stat-info">
            <div className="stat-value">₹{formatPrice(stats.totalRevenue)}</div>
            <div className="stat-label">Total Revenue</div>
          </div>
        </div>
        <div className="stat-card purple">
          <div className="stat-icon">🏷️</div>
          <div className="stat-info">
            <div className="stat-value">{stats.totalProducts}</div>
            <div className="stat-label">Products</div>
          </div>
        </div>
        <div className="stat-card orange">
          <div className="stat-icon">👥</div>
          <div className="stat-info">
            <div className="stat-value">{stats.totalCustomers}</div>
            <div className="stat-label">Customers</div>
          </div>
        </div>
      </div>

      {/* Blockchain Status */}
      <div className={`blockchain-status-card ${chain?.enabled ? 'online' : 'offline'}`}>
        <div className="bc-status-left">
          <span className="bc-dot" />
          <strong>Blockchain: {chain?.enabled ? chain.network : 'Disabled'}</strong>
          {chain?.contractAddress && (
            <span className="bc-addr">Contract: {chain.contractAddress}</span>
          )}
        </div>
        <div className="bc-status-right">
          {chain?.latestBlock && <span>Block #{chain.latestBlock}</span>}
          <Link to="/admin/blockchain" className="bc-link">Details →</Link>
        </div>
      </div>

      <div className="admin-panels">
        {/* Recent Orders */}
        <div className="admin-panel">
          <div className="panel-header">
            <h3>Recent Orders</h3>
            <Link to="/admin/orders">View all →</Link>
          </div>
          <div className="admin-table">
            <div className="table-head">
              <span>Order #</span>
              <span>Customer</span>
              <span>Amount</span>
              <span>Status</span>
            </div>
            {recentOrders.length === 0 && (
              <div className="table-empty">No orders yet</div>
            )}
            {recentOrders.map((o) => (
              <Link to={`/admin/orders/${o.orderNumber}`} key={o.orderNumber} className="table-row">
                <span className="order-num">{o.orderNumber}</span>
                <span>{o.customerName}</span>
                <span>₹{formatPrice(o.totalAmount)}</span>
                <span
                  className="status-badge"
                  style={{ background: STATUS_COLOR[o.status] ?? '#888' }}
                >
                  {o.status}
                </span>
              </Link>
            ))}
          </div>
        </div>

        {/* Low Stock */}
        <div className="admin-panel">
          <div className="panel-header">
            <h3>⚠️ Low Stock Products</h3>
            <Link to="/admin/products">View all →</Link>
          </div>
          <div className="admin-table">
            <div className="table-head">
              <span>Product</span>
              <span>Category</span>
              <span>Stock</span>
            </div>
            {lowStockProducts.length === 0 && (
              <div className="table-empty">All products well stocked ✅</div>
            )}
            {lowStockProducts.map((p) => (
              <Link to={`/admin/products/${p.id}/edit`} key={p.id} className="table-row">
                <span className="product-name-cell">{p.name}</span>
                <span>{p.categoryName}</span>
                <span className={`stock-badge ${p.stockQuantity === 0 ? 'out' : 'low'}`}>
                  {p.stockQuantity === 0 ? 'Out' : p.stockQuantity}
                </span>
              </Link>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

