import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'
import { useAuth } from '../context/AuthContext'
import './ProfilePage.css'

export default function ProfilePage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [stats, setStats] = useState(null)

  useEffect(() => {
    // Load order count for the profile summary
    api.get('/orders', { params: { page: 0, size: 1 } })
      .then((r) => setStats({ totalOrders: r.data.totalElements }))
      .catch(() => {})
  }, [])

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  if (!user) return null

  const initials = user.name
    ? user.name
        .split(' ')
        .map((n) => n[0])
        .join('')
        .toUpperCase()
        .slice(0, 2)
    : 'U'

  return (
    <div className="profile-page">
      <div className="profile-container">
        <div className="profile-card">
          {/* Avatar */}
          <div className="profile-avatar">
            {initials}
          </div>
          <h2>{user.name}</h2>
          <p className="profile-email">{user.email}</p>
          <span className={`profile-role ${user.role === 'ADMIN' ? 'admin' : 'user'}`}>
            {user.role}
          </span>

          {/* Stats */}
          <div className="profile-stats">
            <div className="stat-box">
              <div className="stat-number">{stats?.totalOrders ?? '0'}</div>
              <div className="stat-label">Total Orders</div>
            </div>
            <div className="stat-box">
              <div className="stat-number">⛓️</div>
              <div className="stat-label">Blockchain Verified</div>
            </div>
          </div>

          {/* Quick links */}
          <div className="profile-links">
            <a href="/orders" className="profile-link">📦 My Orders</a>
            <a href="/cart" className="profile-link">🛒 My Cart</a>
            {user.role === 'ADMIN' && (
              <a href="/admin" className="profile-link admin-link">🛡️ Admin Dashboard</a>
            )}
          </div>

          <button className="btn-logout-profile" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>
    </div>
  )
}
