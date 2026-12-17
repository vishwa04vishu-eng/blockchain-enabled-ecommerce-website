import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import api from '../api/axios'
import { useAuth } from '../context/AuthContext'
import { formatPrice } from '../utils/format'
import './SellerStorePages.css'

export default function SellerStorefrontPage() {
  const { sellerId } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [store, setStore] = useState(null)
  const [products, setProducts] = useState([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  useEffect(() => {
    setLoading(true)
    Promise.all([
      api.get(`/sellers/${sellerId}`),
      api.get(`/sellers/${sellerId}/products`, { params: { page, size: 12 } }),
    ])
      .then(([storeResponse, productsResponse]) => {
        setStore(storeResponse.data)
        setProducts(productsResponse.data.content)
        setTotalPages(productsResponse.data.totalPages)
      })
      .catch((requestError) => setError(requestError.response?.data?.message || 'Store could not be loaded.'))
      .finally(() => setLoading(false))
  }, [sellerId, page])

  const addToCart = async (product) => {
    if (!user) {
      navigate('/login')
      return
    }
    try {
      await api.post('/cart/items', { productId: product.id, quantity: 1 })
      setMessage(`${product.name} added to your cart.`)
    } catch (requestError) {
      setMessage(requestError.response?.data?.message || 'Could not add this product to your cart.')
    }
  }

  if (loading) return <p className="store-state">Loading store...</p>
  if (error || !store) return <p className="store-state store-error">{error || 'Store not found.'}</p>

  return (
    <main className="seller-storefront">
      <section className="store-hero">
        <div className="store-hero-mark">{store.storeName.slice(0, 1).toUpperCase()}</div>
        <div className="store-hero-copy">
          <p className="store-eyebrow">SHOPCHAIN SELLER</p>
          <h1>{store.storeName}</h1>
          <span className="store-category-badge">{store.categoryName}</span>
          <p>{store.description || 'Independent ShopChain seller'}</p>
          <div className="store-contact">
            <span>Owner: {store.ownerName}</span>
            {store.phone && <span>Contact: {store.phone}</span>}
          </div>
        </div>
      </section>

      <section className="store-catalog">
        <div className="store-catalog-heading">
          <div><p className="store-eyebrow">THE COLLECTION</p><h2>Products</h2></div>
          <Link to="/stores">All stores</Link>
        </div>
        {message && <p className="store-message" role="status">{message}</p>}
        {products.length === 0 ? (
          <p className="store-state">This store has no products yet.</p>
        ) : (
          <div className="store-product-grid">
            {products.map((product) => (
              <article className="store-product" key={product.id}>
                <Link to={`/products/${product.id}`} className="store-product-image">
                  {product.imageUrl ? <img src={product.imageUrl} alt={product.name} /> : <span>Product</span>}
                </Link>
                <div className="store-product-info">
                  <span>{product.categoryName}</span>
                  <Link to={`/products/${product.id}`}><h3>{product.name}</h3></Link>
                  <strong>₹{formatPrice(product.price)}</strong>
                  <button type="button" onClick={() => addToCart(product)} disabled={!product.inStock}>
                    {product.inStock ? 'Add to cart' : 'Out of stock'}
                  </button>
                </div>
              </article>
            ))}
          </div>
        )}
        {totalPages > 1 && (
          <div className="store-pagination">
            <button type="button" onClick={() => setPage((current) => current - 1)} disabled={page === 0}>Previous</button>
            <span>Page {page + 1} of {totalPages}</span>
            <button type="button" onClick={() => setPage((current) => current + 1)} disabled={page >= totalPages - 1}>Next</button>
          </div>
        )}
      </section>
    </main>
  )
}