import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import './Navbar.css'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">🛒 ShopChain</Link>

        <div className="navbar-links">
          <Link to="/">Home</Link>
          <Link to="/products">Products</Link>
          <Link to="/stores">Stores</Link>

          {user ? (
            <>
              <Link to="/cart">Cart</Link>
              <Link to="/orders">My Orders</Link>
              <Link to="/profile">Profile</Link>
              {user.role === 'ADMIN' && (
                <Link to="/admin" className="admin-nav-link">Admin</Link>
              )}
              {user.role === 'SELLER' && (
                <Link to="/seller/dashboard" className="seller-nav-link">Seller Dashboard</Link>
              )}
              {(user.role === 'CUSTOMER') && (
                <Link to="/register-seller" className="btn-register">Become a Seller</Link>
              )}
              <span className="navbar-user">👤 {user.name}</span>
              <button className="btn-logout" onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register" className="btn-register">Register</Link>
              <Link to="/register-seller" className="seller-register-link">Become a Seller</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  )
}
