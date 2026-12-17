import { Link } from 'react-router-dom'
import './HomePage.css'

export default function HomePage() {
  return (
    <div className="home">
      {/* Hero Section */}
      <section className="hero">
        <div className="hero-content">
          <h1>Shop with <span>Blockchain</span> Trust</h1>
          <p>Every order is cryptographically verified on the blockchain. Shop with complete confidence.</p>
          <div className="hero-buttons">
            <Link to="/products" className="btn-primary">Browse Products</Link>
            <Link to="/register" className="btn-secondary">Create Account</Link>
          </div>
        </div>
        <div className="hero-graphic">
          <div className="chain-icon">⛓️</div>
          <p>Powered by Ethereum Blockchain</p>
        </div>
      </section>

      {/* Features Section */}
      <section className="features">
        <div className="features-grid">
          <div className="feature-card">
            <div className="feature-icon">🔐</div>
            <h3>Secure Payments</h3>
            <p>JWT-secured transactions with industry-standard encryption.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">⛓️</div>
            <h3>Blockchain Verified</h3>
            <p>Every order hash is stored immutably on the Ethereum blockchain.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🚀</div>
            <h3>Fast Delivery</h3>
            <p>Quick processing and real-time order status updates.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">↩️</div>
            <h3>Easy Returns</h3>
            <p>Hassle-free return policy backed by transparent records.</p>
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="cta">
        <h2>Ready to shop smarter?</h2>
        <p>Join thousands of customers who trust ShopChain.</p>
        <Link to="/products" className="btn-primary">Shop Now →</Link>
      </section>
    </div>
  )
}

