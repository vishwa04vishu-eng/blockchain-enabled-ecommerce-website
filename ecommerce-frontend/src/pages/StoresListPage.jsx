import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'
import './SellerStorePages.css'

export default function StoresListPage() {
  const [stores, setStores] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/sellers')
      .then((response) => setStores(response.data))
      .catch(() => setError('Could not load stores. Please try again.'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <main className="store-directory">
      <header className="store-directory-header">
        <div>
          <p className="store-eyebrow">SHOPCHAIN MARKETPLACE</p>
          <h1>Independent stores</h1>
        </div>
        <span>{stores.length} stores</span>
      </header>
      {loading && <p className="store-state">Loading stores...</p>}
      {error && <p className="store-state store-error">{error}</p>}
      {!loading && !error && stores.length === 0 && (
        <p className="store-state">No stores have opened yet.</p>
      )}
      <section className="store-grid">
        {stores.map((store) => (
          <Link to={`/stores/${store.id}`} className="store-listing" key={store.id}>
            <span className="store-listing-mark">{store.storeName.slice(0, 1).toUpperCase()}</span>
            <span className="store-listing-category">{store.categoryName}</span>
            <h2>{store.storeName}</h2>
            <p>{store.description || 'Independent ShopChain seller'}</p>
            <span className="store-listing-owner">By {store.ownerName}</span>
          </Link>
        ))}
      </section>
    </main>
  )
}