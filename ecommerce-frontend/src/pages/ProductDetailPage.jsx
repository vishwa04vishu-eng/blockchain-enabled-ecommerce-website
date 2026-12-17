import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import api from '../api/axios'
import { formatPrice } from '../utils/format'
import { useAuth } from '../context/AuthContext'
import './ProductDetailPage.css'

export default function ProductDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()

  const [product, setProduct]   = useState(null)
  const [loading, setLoading]   = useState(true)
  const [quantity, setQuantity] = useState(1)
  const [adding, setAdding]     = useState(false)
  const [message, setMessage]   = useState(null)

  useEffect(() => {
    api.get(`/products/${id}`)
      .then((res) => setProduct(res.data))
      .catch(() => navigate('/products'))
      .finally(() => setLoading(false))
  }, [id, navigate])

  const handleAddToCart = async () => {
    if (!user) { navigate('/login'); return }
    setAdding(true)
    try {
      await api.post('/cart/items', { productId: product.id, quantity })
      setMessage({ type: 'success', text: '✅ Added to cart!' })
    } catch (err) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Failed to add to cart.' })
    } finally {
      setAdding(false)
      setTimeout(() => setMessage(null), 3000)
    }
  }

  if (loading) return <div className="detail-loading">Loading product...</div>
  if (!product) return null

  const inStock = product.stockQuantity > 0

  return (
    <div className="detail-page">
      <div className="detail-container">

        {/* Image */}
        <div className="detail-image">
          {product.imageUrl
            ? <img src={product.imageUrl} alt={product.name} />
            : <div className="detail-img-placeholder">📦</div>
          }
        </div>

        {/* Info */}
        <div className="detail-info">
          <span className="detail-category">{product.categoryName}</span>
          <h1 className="detail-name">{product.name}</h1>
          {product.sellerId && (
            <p className="detail-seller">
              Sold by <Link to={`/stores/${product.sellerId}`}>{product.sellerStoreName}</Link>
            </p>
          )}
          <p className="detail-price">₹{formatPrice(product.price)}</p>

          <p className="detail-description">
            {product.description || 'No description available.'}
          </p>

          <div className="detail-stock">
            {inStock
              ? <span className="in-stock">✅ In Stock ({product.stockQuantity} available)</span>
              : <span className="out-stock">❌ Out of Stock</span>
            }
          </div>

          {inStock && (
            <div className="detail-qty">
              <label>Quantity:</label>
              <div className="qty-controls">
                <button onClick={() => setQuantity(q => Math.max(1, q - 1))}>−</button>
                <span>{quantity}</span>
                <button onClick={() => setQuantity(q => Math.min(product.stockQuantity, q + 1))}>+</button>
              </div>
            </div>
          )}

          {message && (
            <div className={`detail-message ${message.type}`}>{message.text}</div>
          )}

          <div className="detail-actions">
            <button
              className="btn-add-cart"
              onClick={handleAddToCart}
              disabled={!inStock || adding}
            >
              {adding ? 'Adding...' : '🛒 Add to Cart'}
            </button>
            <button className="btn-back" onClick={() => navigate(-1)}>← Back</button>
          </div>

          {/* Blockchain badge */}
          <div className="blockchain-badge">
            ⛓️ Orders for this product are recorded on the blockchain
          </div>
        </div>
      </div>
    </div>
  )
}

