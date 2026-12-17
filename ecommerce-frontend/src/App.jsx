import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import Navbar from './components/Navbar'

// Phase 10A pages
import HomePage from './pages/HomePage'
import ProductsPage from './pages/ProductsPage'
import ProductDetailPage from './pages/ProductDetailPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import SellerRegisterPage from './pages/SellerRegisterPage'
import StoresListPage from './pages/StoresListPage'
import SellerStorefrontPage from './pages/SellerStorefrontPage'
import SellerDashboardPage from './pages/SellerDashboardPage'
import SellerProductFormPage from './pages/SellerProductFormPage'

// Phase 10B pages
import CartPage from './pages/CartPage'
import CheckoutPage from './pages/CheckoutPage'
import OrdersPage from './pages/OrdersPage'
import OrderDetailPage from './pages/OrderDetailPage'
import BlockchainVerifyPage from './pages/BlockchainVerifyPage'
import ProfilePage from './pages/ProfilePage'

// Phase 10C Admin pages
import AdminDashboard from './pages/admin/AdminDashboard'
import AdminProductsPage from './pages/admin/AdminProductsPage'
import AdminProductFormPage from './pages/admin/AdminProductFormPage'
import AdminOrdersPage from './pages/admin/AdminOrdersPage'
import AdminOrderDetailPage from './pages/admin/AdminOrderDetailPage'
import AdminBlockchainPage from './pages/admin/AdminBlockchainPage'

function PrivateRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div style={{ textAlign: 'center', padding: '5rem', fontSize: '1.2rem' }}>Loading...</div>
  return user ? children : <Navigate to="/login" replace />
}

function AdminRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div style={{ textAlign: 'center', padding: '5rem', fontSize: '1.2rem' }}>Loading...</div>
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== 'ADMIN') return <Navigate to="/" replace />
  return children
}

function SellerRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <div style={{ textAlign: 'center', padding: '5rem', fontSize: '1.2rem' }}>Loading...</div>
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== 'SELLER') return <Navigate to="/" replace />
  return children
}

function GuestRoute({ children }) {
  const { user, loading } = useAuth()
  if (loading) return null
  if (!user) return children
  const destination = user.role === 'ADMIN' ? '/admin' : user.role === 'SELLER' ? '/seller/dashboard' : '/'
  return <Navigate to={destination} replace />
}

export default function App() {
  return (
    <>
      <Navbar />
      <Routes>
        {/* Public - 10A */}
        <Route path="/" element={<HomePage />} />
        <Route path="/products" element={<ProductsPage />} />
        <Route path="/products/:id" element={<ProductDetailPage />} />
        <Route path="/stores" element={<StoresListPage />} />
        <Route path="/stores/:sellerId" element={<SellerStorefrontPage />} />
        <Route path="/login" element={<GuestRoute><LoginPage /></GuestRoute>} />
        <Route path="/register" element={<GuestRoute><RegisterPage /></GuestRoute>} />
        <Route path="/register-seller" element={<SellerRegisterPage />} />

        {/* Customer Protected - 10B */}
        <Route path="/cart" element={<PrivateRoute><CartPage /></PrivateRoute>} />
        <Route path="/checkout" element={<PrivateRoute><CheckoutPage /></PrivateRoute>} />
        <Route path="/orders" element={<PrivateRoute><OrdersPage /></PrivateRoute>} />
        <Route path="/orders/:orderNumber" element={<PrivateRoute><OrderDetailPage /></PrivateRoute>} />
        <Route path="/orders/:orderNumber/verify" element={<PrivateRoute><BlockchainVerifyPage /></PrivateRoute>} />
        <Route path="/profile" element={<PrivateRoute><ProfilePage /></PrivateRoute>} />

        {/* Admin Protected - 10C */}
        <Route path="/admin" element={<AdminRoute><AdminDashboard /></AdminRoute>} />
        <Route path="/admin/products" element={<AdminRoute><AdminProductsPage /></AdminRoute>} />
        <Route path="/admin/products/new" element={<AdminRoute><AdminProductFormPage /></AdminRoute>} />
        <Route path="/admin/products/:id/edit" element={<AdminRoute><AdminProductFormPage /></AdminRoute>} />
        <Route path="/admin/orders" element={<AdminRoute><AdminOrdersPage /></AdminRoute>} />
        <Route path="/admin/orders/:orderNumber" element={<AdminRoute><AdminOrderDetailPage /></AdminRoute>} />
        <Route path="/admin/blockchain" element={<AdminRoute><AdminBlockchainPage /></AdminRoute>} />

        {/* Seller protected */}
        <Route path="/seller/dashboard" element={<SellerRoute><SellerDashboardPage /></SellerRoute>} />
        <Route path="/seller/products/new" element={<SellerRoute><SellerProductFormPage /></SellerRoute>} />
        <Route path="/seller/products/:id/edit" element={<SellerRoute><SellerProductFormPage /></SellerRoute>} />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  )
}
