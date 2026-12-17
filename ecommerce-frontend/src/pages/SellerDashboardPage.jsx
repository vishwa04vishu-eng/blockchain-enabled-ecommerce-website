import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'
import { formatPrice } from '../utils/format'
import './SellerDashboardPage.css'

export default function SellerDashboardPage() {
  const [profile, setProfile] = useState(null)
  const [stats, setStats] = useState(null)
  const [products, setProducts] = useState([])
  const [orders, setOrders] = useState([])
  const [stockDrafts, setStockDrafts] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const loadDashboard = useCallback(() => {
    setLoading(true)
    Promise.all([
      api.get('/seller/profile'),
      api.get('/seller/dashboard'),
      api.get('/seller/products', { params: { page: 0, size: 50 } }),
      api.get('/seller/orders', { params: { page: 0, size: 5 } }),
    ])
      .then(([profileResponse, statsResponse, productsResponse, ordersResponse]) => {
        setProfile(profileResponse.data)
        setStats(statsResponse.data)
        setProducts(productsResponse.data.content)
        setOrders(ordersResponse.data.content)
        setStockDrafts(Object.fromEntries(productsResponse.data.content.map((product) => [product.id, product.stockQuantity])))
        setError('')
      })
      .catch((requestError) => setError(requestError.response?.data?.message || 'Could not load seller dashboard.'))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => { loadDashboard() }, [loadDashboard])

  const updateStock = async (productId) => {
    try {
      await api.patch(`/seller/products/${productId}/stock`, {
        stockQuantity: Number(stockDrafts[productId]),
      })
      loadDashboard()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Stock update failed.')
    }
  }

  const deleteProduct = async (product) => {
    if (!window.confirm(`Delete ${product.name}?`)) return
    try {
      await api.delete(`/seller/products/${product.id}`)
      loadDashboard()
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Product could not be deleted.')
    }
  }

  if (loading) return <p className="seller-dashboard-state">Loading seller portal...</p>
  if (error && !profile) return <p className="seller-dashboard-state seller-dashboard-error">{error}</p>

  return (
    <main className="seller-dashboard">
      <header className="seller-dashboard-header">
        <div>
          <p className="store-eyebrow">SELLER PORTAL · {profile?.categoryName}</p>
          <h1>{profile?.storeName}</h1>
          <p>{profile?.description || 'Manage your store inventory and orders.'}</p>
        </div>
        <div className="seller-dashboard-actions">
          <Link to={`/stores/${profile?.id}`}>View public store</Link>
          <Link className="seller-primary-action" to="/seller/products/new">Add product</Link>
        </div>
      </header>

      {error && <p className="seller-dashboard-error" role="alert">{error}</p>}

      <section className="seller-stats" aria-label="Store statistics">
        <div><span>Products</span><strong>{stats?.totalProducts ?? 0}</strong></div>
        <div><span>Low stock</span><strong>{stats?.lowStockProducts ?? 0}</strong></div>
        <div><span>Orders</span><strong>{stats?.totalOrders ?? 0}</strong></div>
        <div><span>Sales excluding cancelled orders</span><strong>₹{formatPrice(stats?.totalSales)}</strong></div>
      </section>

      <section className="seller-dashboard-section">
        <div className="seller-section-heading"><h2>Your inventory</h2><span>{products.length} shown</span></div>
        {products.length === 0 ? <p className="seller-dashboard-state">You have not listed products yet.</p> : (
          <div className="seller-table-wrap">
            <table className="seller-table">
              <thead><tr><th>Product</th><th>Category</th><th>Price</th><th>Stock</th><th>Actions</th></tr></thead>
              <tbody>
                {products.map((product) => (
                  <tr key={product.id}>
                    <td>{product.name}</td>
                    <td>{product.categoryName}</td>
                    <td>₹{formatPrice(product.price)}</td>
                    <td>
                      <input
                        aria-label={`Stock for ${product.name}`}
                        type="number"
                        min="0"
                        value={stockDrafts[product.id] ?? product.stockQuantity}
                        onChange={(event) => setStockDrafts((current) => ({ ...current, [product.id]: event.target.value }))}
                      />
                      <button type="button" onClick={() => updateStock(product.id)}>Save</button>
                    </td>
                    <td className="seller-row-actions">
                      <Link to={`/seller/products/${product.id}/edit`}>Edit</Link>
                      <button type="button" onClick={() => deleteProduct(product)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="seller-dashboard-section">
        <div className="seller-section-heading"><h2>Recent orders</h2><Link to="#seller-orders">Latest five</Link></div>
        {orders.length === 0 ? <p className="seller-dashboard-state">No orders for your products yet.</p> : (
          <div className="seller-order-list" id="seller-orders">
            {orders.map((order) => (
              <article className="seller-order" key={order.orderNumber}>
                <div className="seller-order-heading">
                  <strong>{order.orderNumber}</strong><span>{order.status}</span>
                  <time>{new Date(order.createdAt).toLocaleDateString()}</time>
                </div>
                <p>{order.shippingName} · {order.shippingPhone}</p>
                <p>{order.shippingAddress}, {order.shippingCity} {order.shippingPostalCode}</p>
                <ul>{order.items.map((item) => (
                  <li key={`${order.orderNumber}-${item.productId}`}>
                    {item.productName} × {item.quantity} · ₹{formatPrice(item.lineTotal)}
                  </li>
                ))}</ul>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  )
}