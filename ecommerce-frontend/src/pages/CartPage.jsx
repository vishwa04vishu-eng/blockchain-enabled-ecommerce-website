import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from '../api/axios'
import { formatPrice } from '../utils/format'
import './CartPage.css'

export default function CartPage() {
  const [cart, setCart]       = useState(null)
  const [loading, setLoading] = useState(true)
  const navigate              = useNavigate()

  const fetchCart = () => {
    setLoading(true)
    api.get('/cart')
      .then((r) => setCart(r.data))
      .finally(() => setLoading(false))
  }

  useEffect(() => { fetchCart() }, [])

  const updateQty = async (productId, quantity) => {
    if (quantity < 1) return removeItem(productId)
    await api.put(`/cart/items/${productId}`, { quantity })
    fetchCart()
  }

  const removeItem = async (productId) => {
    await api.delete(`/cart/items/${productId}`)
    fetchCart()
  }

  const clearCart = async () => {
    await api.delete('/cart')
    fetchCart()
  }

  if (loading) return <div className="cart-loading">Loading cart...</div>

  const items = cart?.items ?? []
  const isEmpty = items.length === 0

  return (
    <div className="cart-page">
      <div className="cart-container">
        <h1 className="cart-title">🛒 Your Cart</h1>

        {isEmpty ? (
          <div className="cart-empty">
            <div className="empty-icon">🛒</div>
            <h3>Your cart is empty</h3>
            <p>Looks like you haven't added anything yet.</p>
            <Link to="/products" className="btn-shop">Start Shopping</Link>
          </div>
        ) : (
          <div className="cart-layout">
            {/* Items */}
            <div className="cart-items">
              <div className="cart-items-header">
                <span>{items.length} item{items.length > 1 ? 's' : ''}</span>
                <button className="btn-clear-cart" onClick={clearCart}>Clear All</button>
              </div>

              {items.map((item) => (
                <div key={item.productId} className="cart-item">
                  <div className="cart-item-img">
                    {item.imageUrl
                      ? <img src={item.imageUrl} alt={item.productName} />
                      : <span>📦</span>
                    }
                  </div>
                  <div className="cart-item-details">
                    <Link to={`/products/${item.productId}`} className="cart-item-name">
                      {item.productName}
                    </Link>
                    <span className="cart-item-price">₹{formatPrice(item.unitPrice)} each</span>
                  </div>
                  <div className="cart-item-qty">
                    <button onClick={() => updateQty(item.productId, item.quantity - 1)}>−</button>
                    <span>{item.quantity}</span>
                    <button onClick={() => updateQty(item.productId, item.quantity + 1)}>+</button>
                  </div>
                  <div className="cart-item-subtotal">
                    ₹{formatPrice(item.subtotal)}
                  </div>
                  <button className="cart-item-remove" onClick={() => removeItem(item.productId)}>✕</button>
                </div>
              ))}
            </div>

            {/* Summary */}
            <div className="cart-summary">
              <h3>Order Summary</h3>
              <div className="summary-row">
                <span>Subtotal</span>
                <span>₹{formatPrice(cart.subtotal)}</span>
              </div>
              <div className="summary-row">
                <span>Shipping</span>
                <span className="free">Calculated at checkout</span>
              </div>
              <div className="summary-row total">
                <span>Total</span>
                <span>₹{formatPrice(cart.subtotal)}</span>
              </div>
              <button
                className="btn-checkout"
                onClick={() => navigate('/checkout')}
              >
                Proceed to Checkout →
              </button>
              <Link to="/products" className="btn-continue">← Continue Shopping</Link>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

