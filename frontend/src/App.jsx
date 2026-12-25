import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar'
import Home from './pages/Home'
import Products from './pages/Products'
import ProductDetails from './pages/ProductDetails'
import Auth from './pages/Auth'
import Cart from './pages/Cart'
import Wishlist from './pages/Wishlist'
import Orders from './pages/Orders'
import TrackOrder from './pages/TrackOrder'
import Profile from './pages/Profile'
import Admin from './pages/Admin'
import { useAuth } from './context/AuthContext'
import { useShop } from './context/ShopContext'

function Protected({ children, admin = false }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" />
  if (admin && user.role !== 'ADMIN') return <Navigate to="/" />
  return children
}

export default function App() {
  const { user } = useAuth()
  const { addToCart } = useShop()

  return (
    <>
      <Navbar />
      <main>
        <Routes>
          <Route path="/" element={<Home addToCart={addToCart} />} />
          <Route path="/products" element={<Products addToCart={addToCart} />} />
          <Route path="/products/:id" element={<ProductDetails addToCart={addToCart} />} />
          <Route path="/track" element={<TrackOrder />} />
          <Route path="/track-order/:id" element={<Protected><TrackOrder /></Protected>} />
          <Route path="/login" element={user ? <Navigate to="/" /> : <Auth mode="login" />} />
          <Route path="/register" element={user ? <Navigate to="/" /> : <Auth mode="register" />} />
          <Route path="/wishlist" element={<Protected><Wishlist /></Protected>} />
          <Route path="/cart" element={<Protected><Cart /></Protected>} />
          <Route path="/orders" element={<Protected><Orders /></Protected>} />
          <Route path="/profile" element={<Protected><Profile /></Protected>} />
          <Route path="/admin" element={<Protected admin><Admin /></Protected>} />
          <Route path="*" element={<div className="section"><h2>Page not found</h2></div>} />
        </Routes>
      </main>
      <footer>© {new Date().getFullYear()} ShopKart. Built with Java, Spring Boot, React and MySQL.</footer>
    </>
  )
}
